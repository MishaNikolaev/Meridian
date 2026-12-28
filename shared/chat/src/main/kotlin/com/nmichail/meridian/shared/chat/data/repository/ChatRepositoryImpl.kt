@file:Suppress("TooManyFunctions")

package com.nmichail.meridian.shared.chat.data.repository

import com.nmichail.meridian.component.photopicker.data.datasource.PhotoLocalDataSource
import com.nmichail.meridian.core.network.error.GatewayCode
import com.nmichail.meridian.core.network.error.GatewayException
import com.nmichail.meridian.core.network.session.SessionRepository
import com.nmichail.meridian.shared.chat.data.api.ChatApi
import com.nmichail.meridian.shared.chat.data.cipher.ChatCipher
import com.nmichail.meridian.shared.chat.data.cipher.encodeOpenedMessage
import com.nmichail.meridian.shared.chat.data.datasource.ChatDataSource
import com.nmichail.meridian.shared.chat.data.datasource.MemberDataSource
import com.nmichail.meridian.shared.chat.data.datasource.MessageDataSource
import com.nmichail.meridian.shared.chat.data.datasource.ReactionDataSource
import com.nmichail.meridian.shared.chat.data.dto.ChatDetailsDto
import com.nmichail.meridian.shared.chat.data.dto.ChatDto
import com.nmichail.meridian.shared.chat.data.dto.ChatTypeDto
import com.nmichail.meridian.shared.chat.data.dto.ChatMemberDto
import com.nmichail.meridian.shared.chat.data.dto.ChatPageDto
import com.nmichail.meridian.shared.chat.data.dto.CreateChatDto
import com.nmichail.meridian.shared.chat.data.dto.DeviceMessageDto
import com.nmichail.meridian.shared.chat.data.dto.MessagePageDto
import com.nmichail.meridian.shared.chat.data.dto.PostMessageDto
import com.nmichail.meridian.shared.chat.data.dto.ReadKindDto
import com.nmichail.meridian.shared.chat.data.dto.ReadRequestDto
import com.nmichail.meridian.shared.chat.data.dto.UserCardDto
import com.nmichail.meridian.shared.chat.data.mapper.displayName
import com.nmichail.meridian.shared.chat.data.mapper.markDeleted
import com.nmichail.meridian.shared.chat.data.mapper.pollEndText
import com.nmichail.meridian.shared.chat.data.mapper.pollText
import com.nmichail.meridian.shared.chat.data.mapper.toDto
import com.nmichail.meridian.shared.chat.data.mapper.toEntity
import com.nmichail.meridian.shared.chat.data.mapper.toProfile
import com.nmichail.meridian.shared.chat.data.mapper.voteText
import com.nmichail.meridian.shared.chat.data.mapper.withPhoto
import com.nmichail.meridian.shared.chat.domain.entity.CatalogChannel
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson
import com.nmichail.meridian.shared.chat.domain.entity.ChatProfile
import com.nmichail.meridian.shared.chat.domain.entity.ChatReaction
import com.nmichail.meridian.shared.chat.domain.entity.ChatThread
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.entity.CreatedChat
import com.nmichail.meridian.shared.chat.domain.entity.PersonStatus
import com.nmichail.meridian.shared.chat.domain.entity.Poll
import com.nmichail.meridian.shared.chat.domain.entity.PollEnd
import com.nmichail.meridian.shared.chat.domain.entity.Vote
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

private val userIdPattern = Regex(
	"[0-9a-f]{8}-(?:[0-9a-f]{4}-){3}[0-9a-f]{12}",
	RegexOption.IGNORE_CASE,
)

class ChatRepositoryImpl @Inject constructor(
	private val api: ChatApi,
	private val sessionRepository: SessionRepository,
	private val memberDataSource: MemberDataSource,
	private val reactionDataSource: ReactionDataSource,
	private val messageDataSource: MessageDataSource,
	private val chatDataSource: ChatDataSource,
	private val photoLocalDataSource: PhotoLocalDataSource,
) : ChatRepository {

	override suspend fun readChat(chatId: String): Chat {
		val dto = api.getChat(chatId).chat
		val photoId = dto.photoId.orEmpty()
		if (photoId.isNotEmpty()) {
			photoLocalDataSource.saveChatPhoto(chatId = chatId, photoId = photoId)
		}
		val title = dto.title?.takeIf { value -> value.isNotBlank() } ?: dto.personName.orEmpty()

		return dto.toEntity(mentioned = false).copy(title = title).withPhoto(photoLocalDataSource)
	}

	override suspend fun readProfile(chatId: String): ChatProfile {
		val details = api.getChat(chatId)
		val selfId = sessionRepository.getUserId()
		val profile = details.chat.toProfile(
			owner = details.members.displayName(selfId),
			members = details.members.map { member ->
				val photoId = member.photoId.orEmpty().ifEmpty { photoLocalDataSource.readPersonPhoto(member.userId) }
				if (photoId.isNotEmpty()) {
					photoLocalDataSource.savePersonPhoto(member.userId, photoId)
				}

				member.toEntity(photoId = photoId).copy(
					displayName = channelMemberName(details.chat, member),
				)
			},
			selfId = selfId.orEmpty(),
		)

		if (profile.photoId.isNotEmpty()) {
			photoLocalDataSource.saveChatPhoto(chatId = chatId, photoId = profile.photoId)
		}

		return profile
	}

	override suspend fun searchPeople(query: String): List<ChatPerson> =
		api.getUsers(query).map { person ->
			person.toEntity(photoId = photoLocalDataSource.readPersonPhoto(person.userId))
		}

	override suspend fun readPeerDeviceIds(chatId: String): List<String> {
		val user = sessionRepository.getUserId() ?: throw IllegalStateException("Session user is missing")
		val next = mutableListOf<String>()
		for (member in api.getChat(chatId).members) {
			if (member.userId == user) {
				continue
			}
			for (device in memberDataSource.getKeys(member.userId).devices) {
				next += device.deviceId
			}
		}
		return next.distinct()
	}

	override suspend fun loadChats(): List<Chat> = mapChats(api.getChats())
		.map { chat ->
			chat.withPhoto(photoLocalDataSource)
		}

	override suspend fun loadCatalog(): List<CatalogChannel> = api.getCatalog().map { channel -> channel.toEntity() }

	override suspend fun joinCatalog(chatId: String): Chat {
		val dto = api.joinCatalog(chatId).chat
		val title = dto.title?.takeIf { value -> value.isNotBlank() } ?: dto.personName.orEmpty()

		return dto.toEntity(mentioned = false).copy(title = title)
	}

	override suspend fun saveChats(chats: List<Chat>) {
		chatDataSource.saveChats(chats.filter { chat -> chat.type != ChatType.CHANNEL })
	}

	override suspend fun readChats(): List<Chat>? = chatDataSource.loadChats()
		?.filter { chat -> chat.type != ChatType.CHANNEL }

	override fun readCachedMessages(chatId: String): ChatThread? = messageDataSource.loadThread(chatId)

	override suspend fun readSelfUsername(chatId: String): String {
		val self = sessionRepository.getUserId() ?: return ""

		return api.getChat(chatId).members
			.firstOrNull { member -> member.userId == self }
			?.username
			.orEmpty()
	}

	override suspend fun createChat(type: ChatType, title: String, usernames: List<String>): CreatedChat {
		val memberIds = usernames.mapNotNull { name ->
			val login = name.trim()

			when {
				login.isEmpty() -> null
				userIdPattern.matches(login) -> login
				else -> loadMemberByUsername(login).userId
			}
		}

		val details = api.createChat(
			CreateChatDto(
				type = type.toDto(),
				title = title.ifBlank { null },
				memberIds = memberIds,
			),
		)

		return mapCreatedChat(details, self = sessionRepository.getUserId())
	}

	override suspend fun findPerson(username: String): ChatPerson {
		val person = loadMemberByUsername(username).toEntity()
		val saved = photoLocalDataSource.readPersonPhoto(person.userId)

		return if (saved.isEmpty()) {
			person
		} else {
			person.copy(photoId = saved)
		}
	}

	private suspend fun loadMemberByUsername(username: String): UserCardDto {
		val login = username.trim()

		if (login.isEmpty()) {
			throw GatewayException(code = GatewayCode.USER_NOT_FOUND)
		}

		return memberDataSource.getUsers(login)
			.firstOrNull { user -> user.username.equals(login, ignoreCase = true) }
			?: throw GatewayException(code = GatewayCode.USER_NOT_FOUND)
	}

	override suspend fun loadStatus(userId: String): PersonStatus {
		val dto = api.getProfile(userId)

		return PersonStatus(
			online = dto.online,
			lastSeenAt = dto.lastSeenAt.orEmpty(),
		)
	}

	override suspend fun loadMessages(chatId: String): ChatThread {
		val thread = loadThread(chatId)
		messageDataSource.saveThread(chatId = chatId, thread = thread)
		return thread
	}

	override suspend fun deleteMessage(messageId: String) {
		api.deleteMessages(messageId).execute()

		messageDataSource.saveDeleted(messageId)
	}

	override suspend fun markRead(messageId: String) {
		api.markRead(
			messageId,
			ReadRequestDto(kind = ReadKindDto.READ),
		).execute()
	}

	override suspend fun sendPoll(chatId: String, threadRoot: String, poll: Poll) {
		postNote(chatId = chatId, threadRoot = threadRoot, text = pollText(poll))
	}

	override suspend fun sendVote(chatId: String, vote: Vote) {
		postNote(chatId = chatId, threadRoot = "", text = voteText(vote))
	}

	override suspend fun sendPollEnd(chatId: String, end: PollEnd) {
		postNote(chatId = chatId, threadRoot = "", text = pollEndText(end))
	}

	private suspend fun postNote(chatId: String, threadRoot: String, text: String) {
		sendMessage(
			chatId = chatId,
			text = text,
			replyAuthor = "",
			replyText = "",
			threadRoot = threadRoot,
			fileId = "",
			fileName = "",
			fileType = "",
			photoId = emptyList(),
			forwardFrom = "",
			forwardPhotoId = "",
			pushPreview = null,
		)
	}

	override suspend fun sendMessage(
		chatId: String,
		text: String,
		replyAuthor: String,
		replyText: String,
		threadRoot: String,
		fileId: String,
		fileName: String,
		fileType: String,
		photoId: List<String>,
		forwardFrom: String,
		forwardPhotoId: String,
		pushPreview: String?,
	) {
		api.sendMessages(
			chatId,
			createMessageRequest(
				chatId = chatId,
				text = text,
				replyAuthor = replyAuthor,
				replyText = replyText,
				threadRoot = threadRoot,
				fileId = fileId,
				fileName = fileName,
				fileType = fileType,
				photoId = photoId,
				forwardFrom = forwardFrom,
				forwardPhotoId = forwardPhotoId,
				pushPreview = pushPreview,
			),
		)
	}

	private fun mapChats(page: ChatPageDto): List<Chat> =
		page.items.filter { item -> item.type != ChatTypeDto.CHANNEL }.map { item ->
			val photo = item.photoId.orEmpty()

			if (photo.isNotEmpty()) {
				photoLocalDataSource.saveChatPhoto(chatId = item.chatId, photoId = photo)
			}

			item.toEntity(mentioned = false).copy(
				title = item.title ?: item.personName ?: "Чат",
			)
		}

	private fun mapCreatedChat(details: ChatDetailsDto, self: String?): CreatedChat {
		val chat = details.chat
		return CreatedChat(
			id = chat.chatId,
			title = chat.title ?: resolvePersonName(self, details.members, chat.personId),
			corporate = chat.corporate,
		)
	}

	private fun resolvePersonName(self: String?, members: List<ChatMemberDto>, personId: String?): String {
		val person = members.firstOrNull { member -> member.userId == personId }
			?: members.firstOrNull { member -> member.userId != self }

		return person?.displayName ?: "Чат"
	}

	private suspend fun loadThread(chatId: String): ChatThread = coroutineScope {
		val self = sessionRepository.getUserId()
		val details = async { api.getChat(chatId) }
		val page = async { api.getMessages(chatId) }
		val saved = reactionDataSource.loadReactions()
		val loaded = page.await()

		messageDataSource.saveDeleted(
			loaded.items.filter { item -> item.deleted }.map { item -> item.messageId },
		)
		reactionDataSource.saveReactions(
			collectOwnReactions(loaded, self).filterKeys { messageId -> messageId !in saved },
		)

		buildChatThread(
			chatId = chatId,
			page = loaded,
			details = details.await(),
			self = self,
			dropped = messageDataSource.loadDeleted(),
			saved = reactionDataSource.loadReactions(),
		)
	}

	private fun collectOwnReactions(page: MessagePageDto, self: String?): Map<String, Set<String>> =
		page.items.mapNotNull { item ->
			val reactions = item.reactions
				.filter { reaction -> reaction.userId == self }
				.map { reaction -> reaction.reaction }
				.toSet()

			if (reactions.isEmpty()) {
				null
			} else {
				item.messageId to reactions
			}
		}.toMap()

	private fun buildChatThread(
		chatId: String,
		page: MessagePageDto,
		details: ChatDetailsDto,
		self: String?,
		dropped: Set<String>,
		saved: Map<String, Set<String>>,
	): ChatThread {
		val names = details.members.associate { member ->
			member.userId to channelMemberName(details.chat, member)
		}
		val chatPhoto = details.chat.photoId.orEmpty()
		if (chatPhoto.isNotEmpty()) {
			photoLocalDataSource.saveChatPhoto(chatId = chatId, photoId = chatPhoto)
		}
		details.members.forEach { member ->
			val photoId = member.photoId.orEmpty()
			if (photoId.isNotEmpty()) {
				photoLocalDataSource.savePersonPhoto(userId = member.userId, photoId = photoId)
			}
		}
		val lines = page.items.map { item ->
			val line = item.toEntity(
				self = self,
				author = names[item.senderUserId],
			).copy(authorPhoto = photoLocalDataSource.readPersonPhoto(item.senderUserId))

			if (item.messageId in dropped) {
				line.markDeleted()
			} else {
				line
			}
		}

		val selfRole = details.members.firstOrNull { member -> member.userId == self }?.role.orEmpty()
		val channel = details.chat.type == ChatTypeDto.CHANNEL
		val writable = !channel || selfRole == "OWNER" || selfRole == "ADMIN"

		return ChatThread(
			lines = lines,
			members = details.members.size,
			readUpTo = page.items.lastOrNull { item -> !item.deleted }?.messageId,
			reactions = mergeSavedReactions(page, self, saved, lines),
			reactionViewers = mapReactionViewers(page, self, names),
			people = details.members
				.filter { member -> member.userId != self }
				.map { member ->
					val photoId = member.photoId.orEmpty().ifEmpty { photoLocalDataSource.readPersonPhoto(member.userId) }
					member.toEntity(photoId = photoId).copy(
						displayName = names[member.userId] ?: member.displayName,
					)
				},
			selfName = names[self].orEmpty(),
			description = details.chat.description.orEmpty(),
			photoId = chatPhoto,
			type = details.chat.type.toEntity(),
			writable = writable,
		)
	}

	private fun mergeSavedReactions(
		page: MessagePageDto,
		self: String?,
		saved: Map<String, Set<String>>,
		lines: List<ChatLine>,
	): Map<String, Set<String>> {
		val added = collectOwnReactions(page, self).filterKeys { messageId -> messageId !in saved }

		return (saved + added).filterKeys { messageId -> lines.any { line -> line.id == messageId } }
	}

	private fun mapReactionViewers(
		page: MessagePageDto,
		self: String?,
		names: Map<String, String>,
	): Map<String, List<ChatReaction>> =
		page.items.associate { item ->
			item.messageId to item.reactions.map { reaction ->
				reaction.toEntity(
					name = names[reaction.userId].orEmpty(),
					mine = reaction.userId == self,
					photoId = photoLocalDataSource.readPersonPhoto(reaction.userId) ?: "",
				)
			}
		}.filterValues { reactions -> reactions.isNotEmpty() }

	private suspend fun createMessageRequest(
		chatId: String,
		text: String,
		replyAuthor: String,
		replyText: String,
		threadRoot: String,
		fileId: String,
		fileName: String,
		fileType: String,
		photoId: List<String>,
		forwardFrom: String,
		forwardPhotoId: String,
		pushPreview: String?,
	): PostMessageDto {
		val encryptedBody = ChatCipher.encrypt(
			chatId = chatId,
			value = encodeOpenedMessage(
				text = text,
				replyAuthor = replyAuthor,
				replyText = replyText,
				fileId = fileId,
				fileName = fileName,
				fileType = fileType,
				forwardFrom = forwardFrom,
				forwardPhotoId = forwardPhotoId,
			),
		)
		val senderDeviceId = sessionRepository.getDeviceId() ?: throw GatewayException(code = GatewayCode.DEVICE_NOT_FOUND)
		val senderUserId = sessionRepository.getUserId()
		val recipientDeviceIds = coroutineScope {
			val members = api.getChat(chatId).members.filter { member -> member.userId != senderUserId }
			members
				.map { member -> async { memberDataSource.getKeys(member.userId).devices.map { device -> device.deviceId } } }
				.flatMap { deferred -> deferred.await() }
		}

		return PostMessageDto(
			clientMessageId = UUID.randomUUID().toString(),
			deviceMessages = (recipientDeviceIds + senderDeviceId).distinct().map { deviceId ->
				DeviceMessageDto(
					deviceId = deviceId,
					body = encryptedBody,
				)
			},
			threadRoot = threadRoot.takeIf { rootId -> rootId.isNotEmpty() },
			photoId = photoId,
			pushPreview = pushPreview,
		)
	}
}

private fun channelMemberName(chat: ChatDto, member: ChatMemberDto): String =
	if (chat.type == ChatTypeDto.CHANNEL && member.role == "OWNER") {
		chat.title.orEmpty().ifBlank { member.displayName }
	} else {
		member.displayName
	}
