package com.nmichail.meridian.features.chat.presentation

import com.nmichail.meridian.core.network.error.presentation.BlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.presentation.DefaultErrorEvent
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.presentation.NonBlockingErrorProcessResult
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.shared.bots.domain.entity.Bot
import com.nmichail.meridian.shared.bots.domain.usecase.LoadBotCardUseCase
import com.nmichail.meridian.shared.chat.domain.realtime.ChatRealtime
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatDiscussion
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.usecase.ClearForwardDraftUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadForwardDraftUseCase
import com.nmichail.meridian.shared.chat.domain.entity.CatalogChannel
import com.nmichail.meridian.shared.chat.domain.usecase.JoinCatalogUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.LoadCatalogUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.LoadChatsUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.MarkChatMentionsUseCase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatsUseCase
import com.nmichail.meridian.shared.push.domain.usecase.UnreadNotificationCountUseCase
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest

class ChatViewModel @Inject constructor(
	private val loadChatsUseCase: LoadChatsUseCase,
	private val markChatMentionsUseCase: MarkChatMentionsUseCase,
	private val readChatsUseCase: ReadChatsUseCase,
	private val unreadNotificationCountUseCase: UnreadNotificationCountUseCase,
	private val chatRealtime: ChatRealtime,
	private val errorDelegate: ErrorDelegate,
	private val router: ChatRouter,
	private val readForwardDraftUseCase: ReadForwardDraftUseCase,
	private val clearForwardDraftUseCase: ClearForwardDraftUseCase,
	private val loadBotCardUseCase: LoadBotCardUseCase,
	private val loadCatalogUseCase: LoadCatalogUseCase,
	private val joinCatalogUseCase: JoinCatalogUseCase,
) : BaseViewModel<ChatState, ChatIntent, ChatEvent>() {

	private companion object {
		val LIVE_BOTS = setOf(
			Bot(bot = "review").bot,
			Bot(bot = "jira").bot,
			Bot(bot = "vacation").bot,
			Bot(bot = "conference").bot,
			Bot(bot = "recordings").bot,
		)
		val MENTION = Regex("@\\{([0-9a-fA-F-]{36})\\|([^}]+)\\}")
	}

	private var updatesJob: Job? = null
	private var notificationsJob: Job? = null

	override fun initState(): ChatState = ChatState.Initial

	override fun applyIntent(intent: ChatIntent) {
		when (intent) {
			is ChatIntent.LoadInitialData   -> handleLoadInitialData()
			is ChatIntent.ChangeCorporate   -> handleChangeCorporate(intent.corporate)
			is ChatIntent.ChangeSection     -> handleChangeSection(intent.section)
			is ChatIntent.OpenSearch        -> handleNavigateToSearch()
			is ChatIntent.OpenNotifications -> handleNavigateToNotifications()
			is ChatIntent.ChangeCreate      -> handleChangeCreate(intent.open)
			is ChatIntent.OpenChat          -> handleOpenChat(intent.chat)
			is ChatIntent.OpenDiscussion    -> handleNavigateToDiscussion(
				chatId = intent.chatId,
				messageId = intent.messageId,
				title = intent.title,
				corporate = intent.corporate,
				personId = intent.personId,
			)

			is ChatIntent.OpenBot           -> handleOpenBot(intent.id, intent.title)
			is ChatIntent.OpenCatalog       -> handleOpenCatalog(intent.channel)
			is ChatIntent.OpenGroup         -> handleNavigateToGroup()
			is ChatIntent.Retry             -> handleRetry()
			is ChatIntent.ChangeServer      -> handleNavigateToWorkspace()
			is ChatIntent.NavigateBack      -> handleNavigateBack()
			is ChatIntent.SyncTitles        -> handleSyncTitles()
			is ChatIntent.CancelForward     -> handleCancelForward()
		}
	}

	private fun handleLoadInitialData() {
		if (state.value != ChatState.Initial) {
			return
		}

		handleRefresh()

		handleListen()
		handleListenNotifications()
	}

	private fun handleChangeCorporate(corporate: Boolean) {
		val current = state.value as? ChatState.Content ?: return

		setState(
			current.copy(corporate = corporate)
		)
	}

	private fun handleChangeSection(section: ChatSection) {
		val current = state.value as? ChatState.Content ?: return

		if (current.section == section) {
			return
		}

		if (current.forwarding && section == ChatSection.DISCUSSIONS) {
			return
		}

		setState(current.copy(section = section))
	}

	private fun handleNavigateToSearch() {
		router.navigateToSearch()
	}

	private fun handleNavigateToNotifications() {
		router.navigateToNotifications()
	}

	private fun handleChangeCreate(open: Boolean) {
		val current = state.value as? ChatState.Content ?: return

		setState(
			current.copy(createOpen = open)
		)
	}

	private fun handleOpenChat(chat: Chat) {
		handleNavigateToConversation(
			chatId = chat.id,
			title = chat.title,
			corporate = chat.isCorporate(),
			personId = chat.personId.orEmpty(),
		)
	}

	private fun handleNavigateToDiscussion(
		chatId: String,
		messageId: String,
		title: String,
		corporate: Boolean,
		personId: String,
	) {
		if (readForwardDraftUseCase() != null) {
			return
		}

		router.navigateToDiscussion(
			chatId = chatId,
			title = title,
			corporate = corporate,
			messageId = messageId,
			personId = personId,
		)
	}

	private fun handleNavigateToGroup() {
		val current = state.value as? ChatState.Content ?: return
		if (current.forwarding) {
			return
		}

		setState(current.copy(createOpen = false))

		router.navigateToGroup()
	}

	private fun handleOpenBot(id: String, title: String) {
		if (readForwardDraftUseCase() != null) {
			return
		}

		if (id in LIVE_BOTS) {
			router.navigateToBotChat(id)
			return
		}

		handleNavigateToConversation(
			chatId = "bot:$id",
			title = title,
			corporate = false,
			personId = "",
		)
	}

	private fun handleCancelForward() {
		clearForwardDraftUseCase()
		val current = state.value as? ChatState.Content ?: return
		setState(current.copy(forwarding = false))
	}

	private fun handleNavigateToConversation(
		chatId: String,
		title: String,
		corporate: Boolean,
		personId: String,
	) {
		router.navigateToConversation(
			chatId = chatId,
			title = title,
			corporate = corporate,
			personId = personId,
		)
	}

	private fun handleNavigateBack() {
		router.navigateBack()
	}

	private fun handleSyncTitles() {
		if (state.value !is ChatState.Content) {
			return
		}

		launchTry {
			val chats = readChatsUseCase() ?: return@launchTry

			handlePublish(
				chats = chats,
				discussions = chats.discussions(),
			)

			handleLoadReview()
			handleLoadJira()
			handleLoadVacation()
			handleLoadConference()
			handleLoadRecordings()
			handleLoadCatalog()
		} catch ::handleRefreshFailure
	}

	private fun handleNavigateToWorkspace() {
		router.navigateToWorkspace()
	}

	private fun handleRetry() {
		handleRefresh()

		handleListen()
	}

	private fun handleListen() {
		if (updatesJob?.isActive == true) {
			return
		}

		chatRealtime.ensureStarted()

		updatesJob = launchTry {
			chatRealtime.chatIds.collect { _ ->
				handleReload()
			}
		} catch ::handleRefreshFailure
	}

	private fun handleListenNotifications() {
		if (notificationsJob?.isActive == true) {
			return
		}

		notificationsJob = launchTry {
			unreadNotificationCountUseCase().collectLatest { count ->
				val current = state.value as? ChatState.Content ?: return@collectLatest
				if (current.unreadNotifications != count) {
					setState(current.copy(unreadNotifications = count))
				}
			}
		} catch { _ ->
			// ignored
		}
	}

	private fun handleRefresh() {
		if (state.value is ChatState.Content) {
			launchTry {
				handleReload()
			} catch ::handleRefreshFailure

			return
		}

		launchTry {
			if (state.value is ChatState.Initial) {
				openCachedOrLoading()
			}

			handleReload()
		} catch ::handleOpenFailure
	}

	private suspend fun openCachedOrLoading() {
		val chats = readChatsUseCase()

		if (chats == null) {
			setState(ChatState.Loading)

			return
		}

		handlePublish(
			chats = chats,
			discussions = chats.discussions(),
		)
	}

	private fun handleOpenFailure(error: Exception) {
		if (state.value is ChatState.Content) {
			handleRefreshFailure(error)

			return
		}

		handleLoadFailure(error)
	}

	private suspend fun handleReload() {
		val chats = markChatMentionsUseCase(loadChatsUseCase())

		handlePublish(
			chats = chats,
			discussions = chats.discussions(),
		)
		handleLoadReview()
		handleLoadJira()
		handleLoadVacation()
		handleLoadConference()
		handleLoadRecordings()
		handleLoadCatalog()
	}

	private fun handlePublish(chats: List<Chat>, discussions: List<ChatDiscussion>) {
		val visible = chats.filter { chat -> chat.type != ChatType.CHANNEL }
		val visibleDiscussions = discussions.filter { discussion -> discussion.type != ChatType.CHANNEL }
		val corporateChats = visible.filter { chat -> chat.isCorporate() }
		val externalTabChats = visible.filter { chat -> !chat.isCorporate() }
		val corporateDiscussions = visibleDiscussions.filter { discussion -> discussion.isCorporate() }
		val externalTabDiscussions = visibleDiscussions.filter { discussion -> !discussion.isCorporate() }
		val forwarding = readForwardDraftUseCase() != null

		when (val current = state.value) {
			is ChatState.Content -> setState(
				current.copy(
					corporateChats = corporateChats,
					externalTabChats = externalTabChats,
					corporateDiscussions = corporateDiscussions,
					externalTabDiscussions = externalTabDiscussions,
					forwarding = forwarding,
					section = if (forwarding && current.section == ChatSection.DISCUSSIONS) {
						ChatSection.ALL
					} else {
						current.section
					},
					createOpen = if (forwarding) false else current.createOpen,
				),
			)

			else                 -> setState(
				ChatState.Content(
					corporate = true,
					section = ChatSection.ALL,
					corporateChats = corporateChats,
					externalTabChats = externalTabChats,
					corporateDiscussions = corporateDiscussions,
					externalTabDiscussions = externalTabDiscussions,
					createOpen = false,
					forwarding = forwarding,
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
			)
		}
	}

	private fun handleLoadFailure(error: Exception) {
		val result = errorDelegate.processBlockingError(
			exception = error,
			retryIntent = ChatIntent.Retry,
			backIntent = null,
		)

		if (result is BlockingErrorProcessResult.NotHandled<*>) {
			setState(ChatState.Error)
		}
	}

	private fun handleRefreshFailure(error: Exception) {
		val result = errorDelegate.processNonBlockingError(error)

		val recommended = (result as? NonBlockingErrorProcessResult.NotHandled)?.recommended ?: return

		setEvent(recommended.toEvent())
	}

	private fun handleLoadReview() {
		launchTry {
			val card = loadBotCardUseCase("review")
			val current = state.value as? ChatState.Content ?: return@launchTry
			if (
				current.reviewPreview == card.preview &&
				current.reviewSentAt == card.sentAt &&
				current.reviewUnread == card.unread
			) {
				return@launchTry
			}

			setState(
				current.copy(
					reviewPreview = card.preview,
					reviewSentAt = card.sentAt,
					reviewUnread = card.unread,
				),
			)
		} catch { _ ->
			// ignored
		}
	}

	private fun handleLoadJira() {
		launchTry {
			val card = loadBotCardUseCase("jira")
			val current = state.value as? ChatState.Content ?: return@launchTry
			if (
				current.jiraPreview == card.preview &&
				current.jiraSentAt == card.sentAt &&
				current.jiraUnread == card.unread
			) {
				return@launchTry
			}

			setState(
				current.copy(
					jiraPreview = card.preview,
					jiraSentAt = card.sentAt,
					jiraUnread = card.unread,
				),
			)
		} catch { _ ->
			// ignored
		}
	}

	private fun handleLoadVacation() {
		launchTry {
			val card = loadBotCardUseCase("vacation")
			val current = state.value as? ChatState.Content ?: return@launchTry

			if (
				current.vacationPreview == card.preview &&
				current.vacationSentAt == card.sentAt &&
				current.vacationUnread == card.unread
			) {
				return@launchTry
			}

			setState(
				current.copy(
					vacationPreview = card.preview,
					vacationSentAt = card.sentAt,
					vacationUnread = card.unread,
				),
			)
		} catch { _ ->
			// ignored
		}
	}

	private fun handleLoadConference() {
		launchTry {
			val card = loadBotCardUseCase("conference")
			val current = state.value as? ChatState.Content ?: return@launchTry
			val preview = plainMention(card.preview)

			if (
				current.conferencePreview == preview &&
				current.conferenceSentAt == card.sentAt &&
				current.conferenceUnread == card.unread
			) {
				return@launchTry
			}

			setState(
				current.copy(
					conferencePreview = preview,
					conferenceSentAt = card.sentAt,
					conferenceUnread = card.unread,
				),
			)
		} catch { _ ->
			// ignored
		}
	}

	private fun handleOpenCatalog(channel: CatalogChannel) {
		if (channel.joined) {
			handleNavigateToConversation(
				chatId = channel.id,
				title = channel.title,
				corporate = true,
				personId = "",
			)
			return
		}

		launchTry {
			val chat = joinCatalogUseCase(channel.id)
			handleLoadCatalog()
			handleReload()
			handleNavigateToConversation(
				chatId = chat.id,
				title = chat.title.ifBlank { channel.title },
				corporate = true,
				personId = "",
			)
		} catch ::handleRefreshFailure
	}

	private fun handleLoadCatalog() {
		launchTry {
			val catalog = loadCatalogUseCase()
			val current = state.value as? ChatState.Content ?: return@launchTry
			if (current.catalog == catalog) {
				return@launchTry
			}

			setState(current.copy(catalog = catalog))
		} catch { _ ->
			// ignored
		}
	}

	private fun handleLoadRecordings() {
		launchTry {
			val card = loadBotCardUseCase("recordings")
			val current = state.value as? ChatState.Content ?: return@launchTry

			if (
				current.recordingsPreview == card.preview &&
				current.recordingsSentAt == card.sentAt &&
				current.recordingsUnread == card.unread
			) {
				return@launchTry
			}

			setState(
				current.copy(
					recordingsPreview = card.preview,
					recordingsSentAt = card.sentAt,
					recordingsUnread = card.unread,
				),
			)
		} catch { _ ->
			// ignored
		}
	}

	private fun plainMention(value: String): String {
		return MENTION.replace(value) { match ->
			"@${match.groupValues[2]}"
		}
	}

	private fun Chat.isCorporate(): Boolean = type != ChatType.DIRECT || corporate

	private fun ChatDiscussion.isCorporate(): Boolean = type != ChatType.DIRECT || corporate

	private fun DefaultErrorEvent.toEvent(): ChatEvent =
		when (this) {
			DefaultErrorEvent.NoConnection -> ChatEvent.NoConnection
			DefaultErrorEvent.Default      -> ChatEvent.Error
		}
}