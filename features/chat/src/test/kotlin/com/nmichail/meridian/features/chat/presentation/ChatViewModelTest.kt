package com.nmichail.meridian.features.chat.presentation

import androidx.lifecycle.Observer
import com.nmichail.meridian.core.network.error.GatewayCode
import com.nmichail.meridian.core.network.error.GatewayException
import com.nmichail.meridian.core.network.error.presentation.BlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.presentation.DefaultErrorEvent
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.presentation.ErrorReactionOptions
import com.nmichail.meridian.core.network.error.presentation.NonBlockingErrorProcessResult
import com.nmichail.meridian.testutils.InstantExecutorExtension
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.testutils.doThrowSafe
import com.nmichail.meridian.shared.bots.domain.entity.BotCard
import com.nmichail.meridian.shared.bots.domain.repository.BotRepository
import com.nmichail.meridian.shared.chat.domain.realtime.ChatRealtime
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.usecase.ClearForwardDraftUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadForwardDraftUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.LoadChatsUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.MarkChatMentionsUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatsUseCase
import com.nmichail.meridian.shared.push.domain.usecase.UnreadNotificationCountUseCase
import java.io.IOException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class, InstantExecutorExtension::class)
class ChatViewModelTest {

	private val loadChatsUseCase: LoadChatsUseCase = mock()
	private val markChatMentionsUseCase: MarkChatMentionsUseCase = mock()
	private val readChatsUseCase: ReadChatsUseCase = mock()
	private val unreadNotificationCountUseCase: UnreadNotificationCountUseCase = mock()
	private val chatRealtime: ChatRealtime = mock { on { chatIds } doReturn MutableSharedFlow() }
	private val errorDelegate: ErrorDelegate = mock()
	private val router: ChatRouter = mock()
	private val readForwardDraftUseCase: ReadForwardDraftUseCase = mock()
	private val clearForwardDraftUseCase: ClearForwardDraftUseCase = mock()
	private val botRepository: BotRepository = mock()
	private val eventObserver: Observer<ChatEvent> = mock()
	private val viewModel = ChatViewModel(
		loadChatsUseCase,
		markChatMentionsUseCase,
		readChatsUseCase,
		unreadNotificationCountUseCase,
		chatRealtime,
		errorDelegate,
		router,
		readForwardDraftUseCase,
		clearForwardDraftUseCase,
		botRepository,
	)
	private val chats = listOf(
		Chat(
			id = "1",
			type = ChatType.DIRECT,
			title = "Анна",
			preview = "",
			fileId = "",
			fileName = "",
			fileType = "",
			sentAt = null,
			unread = 0,
			corporate = true,
			mentioned = false,
			personId = "member",
			discussionRoot = null,
			discussionText = null,
			discussionComment = null,
			discussionSentAt = null,
			photoId = "",
		),
	)
	private val externalChat = Chat(
		id = "ext",
		type = ChatType.DIRECT,
		title = "Кирилл",
		preview = "",
		fileId = "",
		fileName = "",
		fileType = "",
		sentAt = null,
		unread = 0,
		corporate = false,
		mentioned = false,
		personId = "guest",
		discussionRoot = null,
		discussionText = null,
		discussionComment = null,
		discussionSentAt = null,
		photoId = "",
	)
	private val discussionGroup = Chat(
		id = "g",
		type = ChatType.GROUP,
		title = "Смена",
		preview = "тема",
		fileId = "",
		fileName = "",
		fileType = "",
		sentAt = "2026-11-01T00:00:00Z",
		unread = 0,
		corporate = true,
		mentioned = false,
		personId = null,
		discussionRoot = "m",
		discussionText = "тема",
		discussionComment = null,
		discussionSentAt = null,
		photoId = "",
	)
	private val groupChat = Chat(
		id = "g",
		type = ChatType.GROUP,
		title = "Смена",
		preview = "",
		fileId = "",
		fileName = "",
		fileType = "",
		sentAt = null,
		unread = 0,
		corporate = true,
		mentioned = false,
		personId = null,
		discussionRoot = null,
		discussionText = null,
		discussionComment = null,
		discussionSentAt = null,
		photoId = "",
	)
	private val ioException = IOException()
	private val illegalStateException = IllegalStateException()

	@Test
	fun `sync titles EXPECT renamed chat`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn listOf(discussionGroup)
		viewModel.applyIntent(ChatIntent.LoadInitialData)
		whenever(readChatsUseCase.invoke()) doReturn listOf(discussionGroup.copy(title = "Платформа"))

		viewModel.applyIntent(ChatIntent.SyncTitles)
		val content = viewModel.state.value as ChatState.Content

		assertEquals("Платформа", content.corporateChats.single().title)
	}

	@Test
	fun `sync titles EXPECT renamed discussion`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn listOf(discussionGroup)
		viewModel.applyIntent(ChatIntent.LoadInitialData)
		whenever(readChatsUseCase.invoke()) doReturn listOf(discussionGroup.copy(title = "Платформа"))

		viewModel.applyIntent(ChatIntent.SyncTitles)
		val content = viewModel.state.value as ChatState.Content

		assertEquals("Платформа", content.corporateDiscussions.single().title)
	}

	@Test
	fun `load initial data EXPECT content`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats

		viewModel.applyIntent(ChatIntent.LoadInitialData)

		assertEquals(
			ChatState.Content(
				corporate = true,
				section = ChatSection.ALL,
				corporateChats = chats,
				externalTabChats = emptyList(),
				corporateDiscussions = emptyList(),
				externalTabDiscussions = emptyList(),
				createOpen = false,
				forwarding = false,
				unreadNotifications = 0,
				reviewPreview = "",
				reviewSentAt = "",
				reviewUnread = 0,
				jiraPreview = "",
				jiraSentAt = "",
				jiraUnread = 0,
				vacationPreview = "",
				vacationSentAt = "",
				vacationUnread = 0,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `external direct chat EXPECT external list`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats + externalChat

		viewModel.applyIntent(ChatIntent.LoadInitialData)

		assertEquals(
			ChatState.Content(
				corporate = true,
				section = ChatSection.ALL,
				corporateChats = chats,
				externalTabChats = listOf(externalChat),
				corporateDiscussions = emptyList(),
				externalTabDiscussions = emptyList(),
				createOpen = false,
				forwarding = false,
				unreadNotifications = 0,
				reviewPreview = "",
				reviewSentAt = "",
				reviewUnread = 0,
				jiraPreview = "",
				jiraSentAt = "",
				jiraUnread = 0,
				vacationPreview = "",
				vacationSentAt = "",
				vacationUnread = 0,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `cached chats EXPECT kept when reload fails`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(readChatsUseCase.invoke()) doReturn chats
		whenever(loadChatsUseCase.invoke()).doThrowSafe(ioException)

		viewModel.applyIntent(ChatIntent.LoadInitialData)

		assertEquals(
			ChatState.Content(
				corporate = true,
				section = ChatSection.ALL,
				corporateChats = chats,
				externalTabChats = emptyList(),
				corporateDiscussions = emptyList(),
				externalTabDiscussions = emptyList(),
				createOpen = false,
				forwarding = false,
				unreadNotifications = 0,
				reviewPreview = "",
				reviewSentAt = "",
				reviewUnread = 0,
				jiraPreview = "",
				jiraSentAt = "",
				jiraUnread = 0,
				vacationPreview = "",
				vacationSentAt = "",
				vacationUnread = 0,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `load failure EXPECT error`() = runTest {
		whenever(loadChatsUseCase.invoke()).doThrowSafe(ioException)
		whenever(
			errorDelegate.processBlockingError(any(), any<ChatIntent>(), anyOrNull()),
		) doReturn BlockingErrorProcessResult.NotHandled(
			recommended = ErrorReactionOptions.RetryOnly(ChatIntent.Retry),
		)

		viewModel.applyIntent(ChatIntent.LoadInitialData)

		assertEquals(ChatState.Error, viewModel.state.value)
	}

	@Test
	fun `session ended EXPECT loading`() = runTest {
		whenever(loadChatsUseCase.invoke()).doThrowSafe(GatewayException(code = GatewayCode.UNAUTHORIZED))

		viewModel.applyIntent(ChatIntent.LoadInitialData)

		assertEquals(ChatState.Loading, viewModel.state.value)
	}

	@Test
	fun `refresh failure EXPECT no connection event`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()).doReturn(chats) doThrowSafe (ioException)
		whenever(errorDelegate.processNonBlockingError(ioException)) doReturn NonBlockingErrorProcessResult.NotHandled(
			recommended = DefaultErrorEvent.NoConnection,
		)
		viewModel.event.observeForever(eventObserver)
		viewModel.applyIntent(ChatIntent.LoadInitialData)

		viewModel.applyIntent(ChatIntent.Retry)

		verify(eventObserver).onChanged(ChatEvent.NoConnection)
	}

	@Test
	fun `refresh failure EXPECT unknown event`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()).doReturn(chats) doThrowSafe (illegalStateException)
		whenever(errorDelegate.processNonBlockingError(illegalStateException)) doReturn
			NonBlockingErrorProcessResult.NotHandled(recommended = DefaultErrorEvent.Default)
		viewModel.event.observeForever(eventObserver)
		viewModel.applyIntent(ChatIntent.LoadInitialData)

		viewModel.applyIntent(ChatIntent.Retry)

		verify(eventObserver).onChanged(ChatEvent.Error)
	}

	@Test
	fun `refresh failure EXPECT content`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()).doReturn(chats) doThrowSafe (ioException)
		viewModel.applyIntent(ChatIntent.LoadInitialData)

		viewModel.applyIntent(ChatIntent.Retry)

		assertEquals(
			ChatState.Content(
				corporate = true,
				section = ChatSection.ALL,
				corporateChats = chats,
				externalTabChats = emptyList(),
				corporateDiscussions = emptyList(),
				externalTabDiscussions = emptyList(),
				createOpen = false,
				forwarding = false,
				unreadNotifications = 0,
				reviewPreview = "",
				reviewSentAt = "",
				reviewUnread = 0,
				jiraPreview = "",
				jiraSentAt = "",
				jiraUnread = 0,
				vacationPreview = "",
				vacationSentAt = "",
				vacationUnread = 0,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `retry EXPECT chats`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()).doThrowSafe(ioException).doReturn(chats)
		viewModel.applyIntent(ChatIntent.LoadInitialData)

		viewModel.applyIntent(ChatIntent.Retry)

		assertEquals(
			ChatState.Content(
				corporate = true,
				section = ChatSection.ALL,
				corporateChats = chats,
				externalTabChats = emptyList(),
				corporateDiscussions = emptyList(),
				externalTabDiscussions = emptyList(),
				createOpen = false,
				forwarding = false,
				unreadNotifications = 0,
				reviewPreview = "",
				reviewSentAt = "",
				reviewUnread = 0,
				jiraPreview = "",
				jiraSentAt = "",
				jiraUnread = 0,
				vacationPreview = "",
				vacationSentAt = "",
				vacationUnread = 0,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `change server EXPECT workspace`() = runTest {
		viewModel.applyIntent(ChatIntent.ChangeServer)

		verify(router).navigateToWorkspace()
	}

	@Test
	fun `load again EXPECT single refresh`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		viewModel.applyIntent(ChatIntent.LoadInitialData)

		viewModel.applyIntent(ChatIntent.LoadInitialData)

		verify(loadChatsUseCase, times(1)).invoke()
	}

	@Test
	fun `change corporate EXPECT external space`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		viewModel.applyIntent(ChatIntent.LoadInitialData)

		viewModel.applyIntent(ChatIntent.ChangeCorporate(corporate = false))

		assertEquals(
			ChatState.Content(
				corporate = false,
				section = ChatSection.ALL,
				corporateChats = chats,
				externalTabChats = emptyList(),
				corporateDiscussions = emptyList(),
				externalTabDiscussions = emptyList(),
				createOpen = false,
				forwarding = false,
				unreadNotifications = 0,
				reviewPreview = "",
				reviewSentAt = "",
				reviewUnread = 0,
				jiraPreview = "",
				jiraSentAt = "",
				jiraUnread = 0,
				vacationPreview = "",
				vacationSentAt = "",
				vacationUnread = 0,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `open search EXPECT router`() = runTest {
		viewModel.applyIntent(ChatIntent.OpenSearch)

		verify(router).navigateToSearch()
	}

	@Test
	fun `open create EXPECT menu`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		viewModel.applyIntent(ChatIntent.LoadInitialData)

		viewModel.applyIntent(ChatIntent.ChangeCreate(open = true))

		assertEquals(
			ChatState.Content(
				corporate = true,
				section = ChatSection.ALL,
				corporateChats = chats,
				externalTabChats = emptyList(),
				corporateDiscussions = emptyList(),
				externalTabDiscussions = emptyList(),
				createOpen = true,
				forwarding = false,
				unreadNotifications = 0,
				reviewPreview = "",
				reviewSentAt = "",
				reviewUnread = 0,
				jiraPreview = "",
				jiraSentAt = "",
				jiraUnread = 0,
				vacationPreview = "",
				vacationSentAt = "",
				vacationUnread = 0,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `open chat EXPECT conversation`() = runTest {
		viewModel.applyIntent(ChatIntent.OpenChat(chat = chats.first()))

		verify(router).navigateToConversation(
			chatId = "1",
			title = "Анна",
			corporate = true,
			personId = "member",
		)
	}

	@Test
	fun `open group EXPECT corporate conversation`() = runTest {
		viewModel.applyIntent(ChatIntent.OpenChat(chat = groupChat))

		verify(router).navigateToConversation(
			chatId = "g",
			title = "Смена",
			corporate = true,
			personId = "",
		)
	}

	@Test
	fun `open code review bot from chat list EXPECT bot chat screen`() = runTest {
		viewModel.applyIntent(ChatIntent.OpenBot(id = "review", title = "Code Review Bot"))

		verify(router).navigateToBotChat("review")
	}

	@Test
	fun `open jira bot from chat list EXPECT bot chat screen`() = runTest {
		viewModel.applyIntent(ChatIntent.OpenBot(id = "jira", title = "Atlassian Bot"))

		verify(router).navigateToBotChat("jira")
	}

	@Test
	fun `open vacation bot from chat list EXPECT bot chat screen`() = runTest {
		viewModel.applyIntent(ChatIntent.OpenBot(id = "vacation", title = "Vacation Bot"))

		verify(router).navigateToBotChat("vacation")
	}

	@Test
	fun `open other bot from chat list EXPECT bot conversation`() = runTest {
		viewModel.applyIntent(ChatIntent.OpenBot(id = "standup", title = "Standup Bot"))

		verify(router).navigateToConversation(
			chatId = "bot:standup",
			title = "Standup Bot",
			corporate = false,
			personId = "",
		)
	}

	@Test
	fun `navigate back EXPECT router back`() = runTest {
		viewModel.applyIntent(ChatIntent.NavigateBack)

		verify(router).navigateBack()
	}

	@Test
	fun `load EXPECT discussion is the thread`() = runTest {
		val threadChat = chats.first().copy(
			preview = "комментарий",
			sentAt = "2026-10-22T12:00:00Z",
			discussionRoot = "root",
			discussionText = "тема обсуждения",
		)
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn listOf(threadChat)

		viewModel.applyIntent(ChatIntent.LoadInitialData)

		assertEquals(
			ChatState.Content(
				corporate = true,
				section = ChatSection.ALL,
				corporateChats = listOf(threadChat),
				externalTabChats = emptyList(),
				corporateDiscussions = listOf(threadChat).discussions(),
				externalTabDiscussions = emptyList(),
				createOpen = false,
				forwarding = false,
				unreadNotifications = 0,
				reviewPreview = "",
				reviewSentAt = "",
				reviewUnread = 0,
				jiraPreview = "",
				jiraSentAt = "",
				jiraUnread = 0,
				vacationPreview = "",
				vacationSentAt = "",
				vacationUnread = 0,
			),
			viewModel.state.value,
		)
	}

	@Test
	fun `load chat list EXPECT code review bot last message`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		whenever(botRepository.getReviewBotCard()) doReturn BotCard(
			title = "Code Review Bot",
			subtitle = "Бот",
			description = "Описание",
			started = true,
			repository = "MishaNikolaev/Meridian",
			commands = emptyList(),
			preview = "Напоминание",
			sentAt = "2026-12-20T08:00:00Z",
			unread = 2,
		)

		viewModel.applyIntent(ChatIntent.LoadInitialData)
		val content = viewModel.state.value as ChatState.Content

		assertEquals("Напоминание", content.reviewPreview)
	}

	@Test
	fun `load chat list EXPECT code review bot message time`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		whenever(botRepository.getReviewBotCard()) doReturn BotCard(
			title = "Code Review Bot",
			subtitle = "Бот",
			description = "Описание",
			started = true,
			repository = "MishaNikolaev/Meridian",
			commands = emptyList(),
			preview = "Напоминание",
			sentAt = "2026-12-20T08:00:00Z",
			unread = 2,
		)

		viewModel.applyIntent(ChatIntent.LoadInitialData)
		val content = viewModel.state.value as ChatState.Content

		assertEquals("2026-12-20T08:00:00Z", content.reviewSentAt)
	}

	@Test
	fun `load chat list EXPECT code review bot unread count`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		whenever(botRepository.getReviewBotCard()) doReturn BotCard(
			title = "Code Review Bot",
			subtitle = "Бот",
			description = "Описание",
			started = true,
			repository = "MishaNikolaev/Meridian",
			commands = emptyList(),
			preview = "Напоминание",
			sentAt = "2026-12-20T08:00:00Z",
			unread = 2,
		)

		viewModel.applyIntent(ChatIntent.LoadInitialData)
		val content = viewModel.state.value as ChatState.Content

		assertEquals(2, content.reviewUnread)
	}

	@Test
	fun `open discussion EXPECT person`() = runTest {
		viewModel.applyIntent(
			ChatIntent.OpenDiscussion(
				chatId = "1",
				messageId = "root",
				title = "Анна",
				corporate = true,
				personId = "member",
			),
		)

		verify(router).navigateToDiscussion(
			chatId = "1",
			title = "Анна",
			corporate = true,
			messageId = "root",
			personId = "member",
		)
	}
}