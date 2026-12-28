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
import com.nmichail.meridian.shared.bots.domain.usecase.LoadBotCardUseCase
import com.nmichail.meridian.shared.chat.domain.realtime.ChatRealtime
import com.nmichail.meridian.shared.chat.domain.entity.CatalogChannel
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.usecase.ClearForwardDraftUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadForwardDraftUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.JoinCatalogUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.LoadCatalogUseCase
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
@Suppress("LargeClass")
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
	private val loadBotCardUseCase: LoadBotCardUseCase = mock()
	private val loadCatalogUseCase: LoadCatalogUseCase = mock()
	private val joinCatalogUseCase: JoinCatalogUseCase = mock()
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
	private val catalog = listOf(
		CatalogChannel(
			id = "catalog-channel",
			title = "Информационный канал",
			preview = "Объявления про мессенджер и новые функции",
			sentAt = "2026-12-21T08:15:00Z",
			unread = 0,
			joined = false,
		),
	)
	private val catalogChat = groupChat.copy(
		id = catalog.single().id,
		type = ChatType.CHANNEL,
		title = catalog.single().title,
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
				conferencePreview = "",
				conferenceSentAt = "",
				conferenceUnread = 0,
				recordingsPreview = "",
				recordingsSentAt = "",
				recordingsUnread = 0,
				catalog = emptyList(),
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
				conferencePreview = "",
				conferenceSentAt = "",
				conferenceUnread = 0,
				recordingsPreview = "",
				recordingsSentAt = "",
				recordingsUnread = 0,
				catalog = emptyList(),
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
				conferencePreview = "",
				conferenceSentAt = "",
				conferenceUnread = 0,
				recordingsPreview = "",
				recordingsSentAt = "",
				recordingsUnread = 0,
				catalog = emptyList(),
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
				conferencePreview = "",
				conferenceSentAt = "",
				conferenceUnread = 0,
				recordingsPreview = "",
				recordingsSentAt = "",
				recordingsUnread = 0,
				catalog = emptyList(),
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
				conferencePreview = "",
				conferenceSentAt = "",
				conferenceUnread = 0,
				recordingsPreview = "",
				recordingsSentAt = "",
				recordingsUnread = 0,
				catalog = emptyList(),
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
				conferencePreview = "",
				conferenceSentAt = "",
				conferenceUnread = 0,
				recordingsPreview = "",
				recordingsSentAt = "",
				recordingsUnread = 0,
				catalog = emptyList(),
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
				conferencePreview = "",
				conferenceSentAt = "",
				conferenceUnread = 0,
				recordingsPreview = "",
				recordingsSentAt = "",
				recordingsUnread = 0,
				catalog = emptyList(),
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
				conferencePreview = "",
				conferenceSentAt = "",
				conferenceUnread = 0,
				recordingsPreview = "",
				recordingsSentAt = "",
				recordingsUnread = 0,
				catalog = emptyList(),
			),
			viewModel.state.value,
		)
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

	@Test
	fun `load catalog EXPECT channels`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		whenever(loadCatalogUseCase.invoke()) doReturn catalog

		viewModel.applyIntent(ChatIntent.LoadInitialData)
		val content = viewModel.state.value as ChatState.Content

		assertEquals(catalog, content.catalog)
	}

	@Test
	fun `load chats EXPECT catalog omitted`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats + catalogChat

		viewModel.applyIntent(ChatIntent.LoadInitialData)
		val content = viewModel.state.value as ChatState.Content

		assertEquals(chats, content.corporateChats)
	}

	@Test
	fun `open joined catalog EXPECT conversation`() = runTest {
		viewModel.applyIntent(ChatIntent.OpenCatalog(channel = catalog.single().copy(joined = true)))

		verify(router).navigateToConversation(
			chatId = catalogChat.id,
			title = catalogChat.title,
			corporate = true,
			personId = "",
		)
	}

	@Test
	fun `open catalog EXPECT conversation after join`() = runTest {
		whenever(markChatMentionsUseCase.invoke(any())) doAnswer { invocation ->
			invocation.getArgument(0)
		}
		whenever(loadChatsUseCase.invoke()) doReturn chats
		whenever(joinCatalogUseCase.invoke(catalog.single().id)) doReturn catalogChat
		viewModel.applyIntent(ChatIntent.LoadInitialData)

		viewModel.applyIntent(ChatIntent.OpenCatalog(channel = catalog.single()))

		verify(router).navigateToConversation(
			chatId = catalogChat.id,
			title = catalogChat.title,
			corporate = true,
			personId = "",
		)
	}
}
