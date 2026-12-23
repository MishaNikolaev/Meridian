package com.nmichail.meridian.shared.group.data.repository

import com.nmichail.meridian.component.photopicker.data.datasource.PhotoLocalDataSource
import com.nmichail.meridian.core.network.session.SessionRepository
import com.nmichail.meridian.shared.chat.data.api.ChatApi
import com.nmichail.meridian.shared.chat.data.datasource.ChatDataSource
import com.nmichail.meridian.shared.chat.data.dto.AddMemberDto
import com.nmichail.meridian.shared.chat.data.dto.PatchChatDto
import com.nmichail.meridian.shared.chat.data.dto.TransferChatDto
import com.nmichail.meridian.shared.chat.data.mapper.displayName
import com.nmichail.meridian.shared.chat.data.mapper.toEntity
import com.nmichail.meridian.shared.chat.data.mapper.toProfile
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson
import com.nmichail.meridian.shared.chat.domain.entity.ChatProfile
import com.nmichail.meridian.shared.chat.domain.entity.JoinedChat
import com.nmichail.meridian.shared.group.data.api.GroupApi
import com.nmichail.meridian.shared.group.domain.repository.GroupRepository
import javax.inject.Inject

class GroupRepositoryImpl @Inject constructor(
	private val chatApi: ChatApi,
	private val groupApi: GroupApi,
	private val sessionRepository: SessionRepository,
	private val chatDataSource: ChatDataSource,
	private val photoLocalDataSource: PhotoLocalDataSource,
) : GroupRepository {
	override suspend fun readChat(chatId: String): ChatProfile {
		val details = chatApi.getChat(chatId)
		val selfId = sessionRepository.getUserId()
		val profile = details.chat.toProfile(
			owner = details.members.displayName(selfId),
			members = details.members.map { member ->
				val photoId = member.photoId.orEmpty().ifEmpty { photoLocalDataSource.readPersonPhoto(member.userId) }
				if (photoId.isNotEmpty()) {
					photoLocalDataSource.savePersonPhoto(member.userId, photoId)
				}

				member.toEntity(photoId = photoId)
			},
			selfId = selfId.orEmpty(),
		)

		if (profile.photoId.isNotEmpty()) {
			photoLocalDataSource.saveChatPhoto(chatId = chatId, photoId = profile.photoId)
		}

		return profile
	}

	override suspend fun searchPeople(query: String): List<ChatPerson> =
		chatApi.getUsers(query).map { person ->
			person.toEntity(photoId = photoLocalDataSource.readPersonPhoto(person.userId))
		}

	override suspend fun updateChat(
		chatId: String,
		title: String,
		description: String,
		photoId: String,
	): ChatProfile {
		val profile = groupApi.patchChat(
			chatId = chatId,
			body = PatchChatDto(
				title = title,
				description = description,
				photoId = photoId.takeIf { id -> id.isNotEmpty() },
			),
		).chat.toProfile(
			owner = "",
			members = emptyList(),
			selfId = "",
		)

		if (profile.photoId.isNotEmpty()) {
			photoLocalDataSource.saveChatPhoto(chatId = chatId, photoId = profile.photoId)
		} else if (photoId.isNotEmpty()) {
			photoLocalDataSource.saveChatPhoto(chatId = chatId, photoId = photoId)
		}

		val chats = chatDataSource.loadChats()

		if (chats != null) {
			chatDataSource.saveChats(
				chats.map { chat ->
					if (chat.id == chatId) {
						chat.copy(
							title = profile.title,
							photoId = profile.photoId.ifEmpty { photoId }.ifEmpty { chat.photoId },
						)
					} else {
						chat
					}
				},
			)
		}

		return profile
	}

	override suspend fun addChat(chatId: String, userId: String) {
		groupApi.addMember(
			chatId = chatId,
			body = AddMemberDto(userId = userId),
		)
	}

	override suspend fun removeChat(chatId: String, userId: String) {
		groupApi.removeMember(chatId = chatId, userId = userId)
	}

	override suspend fun transferChat(chatId: String, userId: String) {
		groupApi.transfer(
			chatId = chatId,
			body = TransferChatDto(userId = userId),
		)
	}

	override suspend fun promoteChat(chatId: String, userId: String) {
		groupApi.promote(
			chatId = chatId,
			body = TransferChatDto(userId = userId),
		)
	}

	override suspend fun leaveChat(chatId: String) {
		groupApi.leave(chatId = chatId)

		val chats = chatDataSource.loadChats() ?: return

		chatDataSource.saveChats(chats.filter { chat -> chat.id != chatId })
	}

	override suspend fun createInvite(chatId: String): String = groupApi.invite(chatId).code

	override suspend fun acceptInvite(code: String): JoinedChat {
		val chat = groupApi.accept(code).chat
		val photo = chat.photoId.orEmpty()

		if (photo.isNotEmpty()) {
			photoLocalDataSource.saveChatPhoto(chatId = chat.chatId, photoId = photo)
		}

		return JoinedChat(
			id = chat.chatId,
			title = chat.title.orEmpty(),
		)
	}
}
