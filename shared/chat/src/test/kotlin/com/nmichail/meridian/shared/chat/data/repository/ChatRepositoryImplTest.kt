package com.nmichail.meridian.shared.chat.data.repository

import com.nmichail.meridian.component.photopicker.data.datasource.PhotoLocalDataSource
import com.nmichail.meridian.core.network.error.GatewayException
import com.nmichail.meridian.core.network.session.SessionRepository
import com.nmichail.meridian.shared.chat.data.api.ChatApi
import com.nmichail.meridian.shared.chat.data.datasource.ChatDataSource
import com.nmichail.meridian.shared.chat.data.datasource.MemberDataSource
import com.nmichail.meridian.shared.chat.data.datasource.MessageDataSource
import com.nmichail.meridian.shared.chat.data.datasource.ReactionDataSource
import com.nmichail.meridian.shared.chat.data.dto.ChatDetailsDto
import com.nmichail.meridian.shared.chat.data.dto.ChatMemberDto
import com.nmichail.meridian.shared.chat.data.dto.ChatPageDto
import com.nmichail.meridian.shared.chat.data.dto.ChatDto
import com.nmichail.meridian.shared.chat.data.dto.ChatTypeDto
import com.nmichail.meridian.shared.chat.data.dto.CreateChatDto
import com.nmichail.meridian.shared.chat.data.dto.MessageDto
import com.nmichail.meridian.shared.chat.data.dto.MessagePageDto
import com.nmichail.meridian.shared.chat.data.dto.ReactionDto
import com.nmichail.meridian.shared.chat.data.dto.ReadKindDto
import com.nmichail.meridian.shared.chat.data.dto.ReadRequestDto
import com.nmichail.meridian.shared.chat.data.dto.UserCardDto
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.domain.entity.ChatThread
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.entity.CreatedChat
import io.ktor.client.statement.HttpStatement
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class ChatRepositoryImplTest {
	private val api: ChatApi = mock()
	private val sessionRepository: SessionRepository = mock()
	private val chatDataSource: ChatDataSource = mock()
	private val memberDataSource: MemberDataSource = mock()
	private val reactionDataSource: ReactionDataSource = mock()
	private val messageDataSource: MessageDataSource = mock()
	private val photoLocalDataSource: PhotoLocalDataSource = mock()

	private val repository = ChatRepositoryImpl(
		api = api,
		sessionRepository = sessionRepository,
		memberDataSource = memberDataSource,
		reactionDataSource = reactionDataSource,
		messageDataSource = messageDataSource,
		chatDataSource = chatDataSource,
		photoLocalDataSource = photoLocalDataSource,
	)

	private val chatDetails = ChatDetailsDto(
		chat = ChatDto(
			chatId = "1",
			type = ChatTypeDto.DIRECT,
			title = "Анна",
			personId = null,
			personName = null,
			unreadCount = 0,
			lastMessage = null,
			lastDiscussion = null,
			corporate = true,
			description = null,
			photoId = null,
		),
		members = listOf(
			ChatMemberDto(userId = "self", username = "chief", displayName = "Сергей", role = "", photoId = null),
		),
	)

	private val message = MessageDto(
		messageId = "message",
		chatId = "1",
		senderUserId = "self",
		createdAt = "2026-01-01T00:00:00Z",
		deleted = false,
		deviceMessages = emptyList(),
		reactions = emptyList(),
		threadRoot = null,
		notice = null,
	)

	private val deletedMessagePage = MessagePageDto(items = listOf(message.copy(deleted = true)))

	private val deletedMessageLine = ChatLine(
		id = "message",
		mine = true,
		text = "Сообщение удалено",
		sentAt = "2026-01-01T00:00:00Z",
		author = null,
		authorId = "self",
		replyAuthor = null,
		replyText = null,
		threadRoot = null,
		deleted = true,
		edited = false,
		service = false,
		fileId = "",
		fileName = "",
		fileType = "",
		poll = null,
		vote = null,
		end = null,
		loudness = emptyList(),
		authorPhoto = "",
		forwardFrom = null,
		forwardPhotoId = "",
	)

	private val chatThread = ChatThread(
		lines = listOf(deletedMessageLine),
		members = 1,
		readUpTo = null,
		reactions = emptyMap(),
		reactionViewers = emptyMap(),
		people = emptyList(),
		selfName = "Сергей",
		description = "",
		photoId = "",
		writable = true,
		type = ChatType.DIRECT,
	)

	private val groupChatDto = ChatDto(
		chatId = "1",
		type = ChatTypeDto.GROUP,
		title = "Обсуждение",
		personId = null,
		personName = null,
		unreadCount = 2,
		lastMessage = null,
		lastDiscussion = null,
		corporate = true,
		description = null,
		photoId = null,
	)

	private val chatPage = ChatPageDto(items = listOf(groupChatDto))

	private val groupChat = Chat(
		id = "1",
		type = ChatType.GROUP,
		title = "Обсуждение",
		preview = "",
		fileId = "",
		fileName = "",
		fileType = "",
		sentAt = null,
		unread = 2,
		corporate = true,
		mentioned = false,
		personId = null,
		discussionRoot = null,
		discussionText = null,
		discussionComment = null,
		discussionSentAt = null,
		photoId = "",
	)

	@Test
	fun `load chats EXPECT summaries`() = runTest {
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(api.getChats()) doReturn chatPage

		whenever(photoLocalDataSource.readChatPhoto("1")) doReturn ""

		val actual = repository.loadChats()

		assertEquals(listOf(groupChat), actual)
	}

	@Test
	fun `load chats EXPECT catalog omitted`() = runTest {
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(api.getChats()) doReturn ChatPageDto(
			items = listOf(
				groupChatDto,
				groupChatDto.copy(
					chatId = "catalog-channel",
					type = ChatTypeDto.CHANNEL,
					title = "Информационный канал",
				),
			),
		)
		whenever(photoLocalDataSource.readChatPhoto("1")) doReturn ""

		val actual = repository.loadChats()

		assertEquals(listOf(groupChat), actual)
	}

	@Test
	fun `create direct chat EXPECT created chat`() = runTest {
		whenever(memberDataSource.getUsers("member")) doReturn listOf(
			UserCardDto(userId = "member-id", username = "member", displayName = "Анна"),
		)
		whenever(
			api.createChat(
				CreateChatDto(
					type = ChatTypeDto.DIRECT,
					title = null,
					memberIds = listOf("member-id"),
				),
			),
		) doReturn chatDetails

		val actual = repository.createChat(ChatType.DIRECT, "", listOf("member"))

		assertEquals(
			CreatedChat(
				id = "1",
				title = "Анна",
				corporate = true,
			),
			actual,
		)
	}

	@Test
	fun `create direct chat by id EXPECT no lookup`() = runTest {
		val peer = "2f288e3d-c526-4f8d-b4bf-28c4779fd60a"
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(
			api.createChat(
				CreateChatDto(
					type = ChatTypeDto.DIRECT,
					title = null,
					memberIds = listOf(peer),
				),
			),
		) doReturn chatDetails

		repository.createChat(ChatType.DIRECT, "", listOf(peer))

		verify(memberDataSource, never()).getUsers(peer)
	}

	@Test
	fun `create without login EXPECT no user lookup`() = runTest {
		whenever(
			api.createChat(
				CreateChatDto(
					type = ChatTypeDto.GROUP,
					title = "Обсуждение",
					memberIds = emptyList(),
				),
			),
		) doReturn chatDetails.copy(chat = chatDetails.chat.copy(title = "Обсуждение"))

		repository.createChat(ChatType.GROUP, "Обсуждение", listOf(" "))

		verify(memberDataSource, never()).getUsers(any())
	}

	@Test
	fun `unknown login EXPECT user not found`() = runTest {
		whenever(memberDataSource.getUsers("ghost")) doReturn emptyList()

		assertThrows<GatewayException> {
			repository.createChat(ChatType.DIRECT, "", listOf("ghost"))
		}
	}

	@Test
	fun `load channel message EXPECT channel author`() = runTest {
		val channelId = "channel"
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(api.getChat(channelId)) doReturn ChatDetailsDto(
			chat = ChatDto(
				chatId = channelId,
				type = ChatTypeDto.CHANNEL,
				title = "Новости компании",
				personId = null,
				personName = null,
				unreadCount = 0,
				lastMessage = null,
				lastDiscussion = null,
				corporate = true,
				description = "Новости",
				photoId = null,
			),
			members = listOf(
				ChatMemberDto(userId = "self", username = "anna", displayName = "Анна", role = "MEMBER", photoId = null),
				ChatMemberDto(
					userId = "publisher",
					username = "meridian-channel",
					displayName = "Канал",
					role = "OWNER",
					photoId = null,
				),
			),
		)
		whenever(photoLocalDataSource.readPersonPhoto("self")) doReturn ""
		whenever(photoLocalDataSource.readPersonPhoto("publisher")) doReturn ""
		whenever(api.getMessages(channelId)) doReturn MessagePageDto(
			items = listOf(
				message.copy(
					chatId = channelId,
					senderUserId = "publisher",
				),
			),
		)

		val actual = repository.loadMessages(channelId)

		assertEquals("Новости компании", actual.lines.first().author)
	}

	@Test
	fun `load deleted message EXPECT empty text`() = runTest {
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(api.getChat("1")) doReturn chatDetails
		whenever(photoLocalDataSource.readPersonPhoto("self")) doReturn ""
		whenever(api.getMessages("1")) doReturn deletedMessagePage

		val actual = repository.loadMessages("1")

		assertEquals("Сообщение удалено", actual.lines.first().text)
	}

	@Test
	fun `load deleted message EXPECT deleted`() = runTest {
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(api.getChat("1")) doReturn chatDetails
		whenever(photoLocalDataSource.readPersonPhoto("self")) doReturn ""
		whenever(api.getMessages("1")) doReturn deletedMessagePage

		val actual = repository.loadMessages("1")

		assertEquals(true, actual.lines.first().deleted)
	}

	@Test
	fun `load deleted message EXPECT no read target`() = runTest {
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(api.getChat("1")) doReturn chatDetails
		whenever(photoLocalDataSource.readPersonPhoto("self")) doReturn ""
		whenever(api.getMessages("1")) doReturn deletedMessagePage

		val actual = repository.loadMessages("1")

		assertEquals(chatThread, actual)
	}

	@Test
	fun `load messages EXPECT cached reaction`() = runTest {
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(api.getChat("1")) doReturn chatDetails
		whenever(photoLocalDataSource.readPersonPhoto("self")) doReturn ""
		whenever(api.getMessages("1")) doReturn MessagePageDto(items = listOf(message))
		whenever(reactionDataSource.loadReactions()) doReturn mapOf("message" to setOf("LIKE"))

		val actual = repository.loadMessages("1")

		assertEquals(mapOf("message" to setOf("LIKE")), actual.reactions)
	}

	@Test
	fun `load messages EXPECT server reaction`() = runTest {
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(api.getChat("1")) doReturn chatDetails
		whenever(photoLocalDataSource.readPersonPhoto("self")) doReturn ""
		whenever(api.getMessages("1")) doReturn MessagePageDto(
			items = listOf(
				message.copy(
					reactions = listOf(
						ReactionDto(
							userId = "other",
							reaction = "FIRE",
							createdAt = null,
						),
						ReactionDto(
							userId = "self",
							reaction = "LIKE",
							createdAt = null,
						),
					),
				),
			),
		)

		val actual = repository.loadMessages("1")

		assertEquals(mapOf("message" to setOf("LIKE")), actual.reactions)
	}

	@Test
	fun `load cached deletion EXPECT tombstone`() = runTest {
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(api.getChat("1")) doReturn chatDetails
		whenever(photoLocalDataSource.readPersonPhoto("self")) doReturn ""
		whenever(api.getMessages("1")) doReturn MessagePageDto(items = listOf(message))
		whenever(messageDataSource.loadDeleted()) doReturn setOf("message")

		val actual = repository.loadMessages("1")

		assertEquals("Сообщение удалено", actual.lines.first().text)
	}

	@Test
	fun `load cached deletion EXPECT deleted`() = runTest {
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(api.getChat("1")) doReturn chatDetails
		whenever(photoLocalDataSource.readPersonPhoto("self")) doReturn ""
		whenever(api.getMessages("1")) doReturn MessagePageDto(items = listOf(message))
		whenever(messageDataSource.loadDeleted()) doReturn setOf("message")

		val actual = repository.loadMessages("1")

		assertEquals(true, actual.lines.first().deleted)
	}

	@Test
	fun `delete EXPECT request`() = runTest {
		val statement: HttpStatement = mock()
		whenever(api.deleteMessages("message")) doReturn statement

		repository.deleteMessage("message")

		verify(api).deleteMessages("message")
	}

	@Test
	fun `delete EXPECT remembered`() = runTest {
		val statement: HttpStatement = mock()
		whenever(api.deleteMessages("message")) doReturn statement

		repository.deleteMessage("message")

		verify(messageDataSource).saveDeleted("message")
	}

	@Test
	fun `mark read EXPECT read request`() = runTest {
		val statement: HttpStatement = mock()
		whenever(api.markRead("message", ReadRequestDto(kind = ReadKindDto.READ))) doReturn statement

		repository.markRead("message")

		verify(api).markRead("message", ReadRequestDto(kind = ReadKindDto.READ))
	}
}
