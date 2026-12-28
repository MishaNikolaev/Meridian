package com.nmichail.meridian.features.chat.presentation

import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.shared.bots.domain.entity.BotCard
import com.nmichail.meridian.shared.bots.domain.usecase.LoadBotCardUseCase
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.realtime.ChatRealtime
import com.nmichail.meridian.shared.chat.domain.usecase.ClearForwardDraftUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.JoinCatalogUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.LoadCatalogUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.LoadChatsUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.MarkChatMentionsUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatsUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadForwardDraftUseCase
import com.nmichail.meridian.shared.push.domain.usecase.UnreadNotificationCountUseCase
import com.nmichail.meridian.testutils.InstantExecutorExtension
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class, InstantExecutorExtension::class)
class ChatViewModelJiraBotTest {

	private val loadChatsUseCase: LoadChatsUseCase = mock()
	private val markChatMentionsUseCase: MarkChatMentionsUseCase = mock()
	private val readChatsUseCase: ReadChatsUseCase = mock()
	private val unreadNotificationCountUseCase: UnreadNotificationCountUseCase = mock()
	private val chatRealtime: ChatRealtime = mock { on { chatIds } doReturn MutableSharedFlow() }
	private val errorDelegate: ErrorDelegate = mock()
	private val router: ChatRouter = mock()
	private val readForwardDraftUseCase: ReadForwardDraftUseCase = mock()
	private val clearForwardDraftUseCase: ClearForwardDraftUseCase = mock()
	private val loadBotCardUseCase: LoadBotCardUseCase = mock()
	private val loadCatalogUseCase: LoadCatalogUseCase = mock()
	private val joinCatalogUseCase: JoinCatalogUseCase = mock()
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
		loadBotCardUseCase,
		loadCatalogUseCase,
		joinCatalogUseCase,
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
	private val card = BotCard(
		title = "Atlassian Bot",
		subtitle = "Бот",
		description = "Описание",
		started = true,
		repository = "JAS",
		commands = emptyList(),
		preview = "JAS-0006 Автотесты экрана регистрации",
		sentAt = "2026-12-21T13:37:00Z",
		unread = 1,
	)

	@Test
	fun `load chat list EXPECT atlassian bot last message`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		whenever(loadBotCardUseCase("jira")) doReturn card

		viewModel.applyIntent(ChatIntent.LoadInitialData)
		val content = viewModel.state.value as ChatState.Content

		assertEquals("JAS-0006 Автотесты экрана регистрации", content.jiraPreview)
	}

	@Test
	fun `load chat list EXPECT atlassian bot message time`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		whenever(loadBotCardUseCase("jira")) doReturn card

		viewModel.applyIntent(ChatIntent.LoadInitialData)
		val content = viewModel.state.value as ChatState.Content

		assertEquals("2026-12-21T13:37:00Z", content.jiraSentAt)
	}

	@Test
	fun `load chat list EXPECT atlassian bot unread count`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		whenever(loadBotCardUseCase("jira")) doReturn card

		viewModel.applyIntent(ChatIntent.LoadInitialData)
		val content = viewModel.state.value as ChatState.Content

		assertEquals(1, content.jiraUnread)
	}

	@Test
	fun `load chat list EXPECT conference preview with participant name`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		whenever(loadBotCardUseCase("conference")) doReturn card.copy(
			preview = "Удалён участник @{12c606f4-198d-46ec-8670-4d551e1a53fe|Соколова Ольга Александровна} из конференции DemoTFI",
		)

		viewModel.applyIntent(ChatIntent.LoadInitialData)

		assertEquals(
			"Удалён участник @Соколова Ольга Александровна из конференции DemoTFI",
			(viewModel.state.value as ChatState.Content).conferencePreview,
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
	fun `load chat list EXPECT recordings preview`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		whenever(loadBotCardUseCase("recordings")) doReturn card.copy(preview = "Запись конференции")

		viewModel.applyIntent(ChatIntent.LoadInitialData)

		assertEquals(
			"Запись конференции",
			(viewModel.state.value as ChatState.Content).recordingsPreview,
		)
	}

	@Test
	fun `open recordings bot from chat list EXPECT bot chat screen`() = runTest {
		viewModel.applyIntent(ChatIntent.OpenBot(id = "recordings", title = "Recordings Bot"))

		verify(router).navigateToBotChat("recordings")
	}

	@Test
	fun `open conference bot from chat list EXPECT bot chat screen`() = runTest {
		viewModel.applyIntent(ChatIntent.OpenBot(id = "conference", title = "Conference Notifier Bot"))

		verify(router).navigateToBotChat("conference")
	}

	@Test
	fun `load chat list EXPECT code review bot last message`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		whenever(loadBotCardUseCase("review")) doReturn card.copy(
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
		whenever(loadBotCardUseCase("review")) doReturn card.copy(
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
		whenever(loadBotCardUseCase("review")) doReturn card.copy(
			preview = "Напоминание",
			sentAt = "2026-12-20T08:00:00Z",
			unread = 2,
		)

		viewModel.applyIntent(ChatIntent.LoadInitialData)
		val content = viewModel.state.value as ChatState.Content

		assertEquals(2, content.reviewUnread)
	}

	@Test
	fun `open other bot from chat list EXPECT bot conversation`() = runTest {
		viewModel.applyIntent(ChatIntent.OpenBot(id = "other", title = "Other Bot"))

		verify(router).navigateToConversation(
			chatId = "bot:other",
			title = "Other Bot",
			corporate = false,
			personId = "",
		)
	}
}