package com.nmichail.meridian.features.bots.presentation

import com.nmichail.meridian.core.network.error.presentation.BlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.presentation.DefaultErrorEvent
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.presentation.NonBlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.shared.bots.domain.entity.BotMessage
import com.nmichail.meridian.shared.bots.domain.usecase.ActBotMessageUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.LoadBotMessagesUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.SendBotMessageUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.StartBotUseCase
import com.nmichail.meridian.shared.bots.recordings.domain.usecase.DownloadRecordUseCase
import com.nmichail.meridian.shared.organization.domain.usecase.ReadOrganizationMembersUseCase
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import javax.inject.Inject

class BotChatViewModel @Inject constructor(
	private val startBotUseCase: StartBotUseCase,
	private val loadBotMessagesUseCase: LoadBotMessagesUseCase,
	private val sendBotMessageUseCase: SendBotMessageUseCase,
	private val actBotMessageUseCase: ActBotMessageUseCase,
	private val downloadRecordUseCase: DownloadRecordUseCase,
	private val readOrganizationMembersUseCase: ReadOrganizationMembersUseCase,
	private val getUserIdUseCase: GetUserIdUseCase,
	private val errorDelegate: ErrorDelegate,
	private val router: BotsRouter,
) : BaseViewModel<BotChatState, BotChatIntent, BotChatEvent>() {

	override fun initState(): BotChatState = BotChatState.Initial

	override fun applyIntent(intent: BotChatIntent) {
		when (intent) {
			is BotChatIntent.Load    -> handleLoad(intent)
			BotChatIntent.Back       -> handleNavigateBack()
			BotChatIntent.OpenCard   -> handleOpenCard()
			is BotChatIntent.Draft   -> handleDraft(intent.text)
			BotChatIntent.Send       -> handleSend()
			is BotChatIntent.Action  -> handleAction(intent)
			is BotChatIntent.OpenLink -> handleOpenLink(intent.url)
			is BotChatIntent.OpenPerson -> handleOpenPerson(intent.username)
		}
	}

	private fun handleLoad(load: BotChatIntent.Load) {
		if (state.value is BotChatState.Loading) {
			return
		}

		if (state.value is BotChatState.Initial || state.value is BotChatState.Error) {
			setState(BotChatState.Loading)
		}

		launchTry {
			startBotUseCase(load.botId)
			handlePublish(
				loadBotMessagesUseCase(load.botId),
				botId = load.botId,
				messageId = load.messageId,
			)
		} catch { error ->
			handleLoadFailure(error, load.botId, load.messageId)
		}
	}

	private fun handleNavigateBack() {
		router.navigateBack()
	}

	private fun handleOpenCard() {
		val botId = (state.value as? BotChatState.Content)?.botId ?: return
		router.navigateToCard(botId)
	}

	private fun handleDraft(text: String) {
		val current = state.value as? BotChatState.Content ?: return
		setState(current.copy(draft = text))
	}

	private fun handleSend() {
		val current = state.value as? BotChatState.Content ?: return
		val text = current.draft.trim()
		if (text.isEmpty() || current.sending) {
			return
		}

		setState(current.copy(sending = true))

		launchTry {
			sendBotMessageUseCase(current.botId, text)
			handlePublish(loadBotMessagesUseCase(current.botId), botId = current.botId, draft = "")
		} catch { error ->
			val latest = state.value as? BotChatState.Content ?: return@catch
			setState(latest.copy(sending = false))
			handleActionFailure(error)
		}
	}

	private fun handleOpenPerson(username: String) {
		launchTry {
			val member = readOrganizationMembersUseCase().firstOrNull { member ->
				member.userId.equals(username, ignoreCase = true) ||
					member.username.equals(username, ignoreCase = true) ||
					member.displayName.equals(username, ignoreCase = true)
			} ?: return@launchTry
			router.navigateToPerson(member.userId, corporate = true)
		} catch ::handleActionFailure
	}

	private fun handleOpenLink(url: String) {
		val recording = recordingLink(url)
		if (recording != null) {
			launchTry {
				val file = downloadRecordUseCase(recording.id, recording.format)
				setEvent(BotChatEvent.OpenFile(name = file.name, type = file.type, bytes = file.bytes))
			} catch { error ->
				handleDownloadFailure(error)
			}
			return
		}
		val code = conferenceCode(url)
		if (code != null) {
			router.openConference(code, conferenceTitle(url))
		} else {
			router.openLink(url)
		}
	}

	private fun handleAction(intent: BotChatIntent.Action) {
		if (intent.action == "open" && intent.url.isNotBlank()) {
			handleOpenLink(intent.url)
			return
		}

		val botId = (state.value as? BotChatState.Content)?.botId ?: return

		launchTry {
			actBotMessageUseCase(botId, intent.messageId, intent.action)
			handlePublish(loadBotMessagesUseCase(botId), botId = botId)
			if (intent.action == "open") {
				val url = (state.value as? BotChatState.Content)?.messages?.lastOrNull()?.url.orEmpty()
				if (url.isNotBlank()) {
					handleOpenLink(url)
				}
			}
		} catch ::handleActionFailure
	}

	private fun handlePublish(
		messages: List<BotMessage>,
		botId: String,
		draft: String? = null,
		messageId: String? = null,
	) {
		val current = state.value as? BotChatState.Content
		setState(
			BotChatState.Content(
				messages = messages,
				draft = draft ?: current?.draft.orEmpty(),
				sending = false,
				messageId = messageId ?: current?.messageId.orEmpty(),
				botId = botId,
				selfId = getUserIdUseCase().orEmpty(),
			),
		)
	}

	private fun handleLoadFailure(error: Exception, botId: String, messageId: String) {
		val result = errorDelegate.processBlockingError(
			exception = error,
			retryIntent = BotChatIntent.Load(botId = botId, messageId = messageId),
			backIntent = BotChatIntent.Back,
		)

		if (result is BlockingErrorProcessResult.Handled) {
			return
		}

		setState(BotChatState.Error(message = error.userMessage()))
	}

	private fun handleActionFailure(error: Exception) {
		val current = state.value as? BotChatState.Content
		errorDelegate.processBlockingError(
			exception = error,
			retryIntent = BotChatIntent.Load(
				botId = current?.botId.orEmpty(),
				messageId = current?.messageId.orEmpty(),
			),
			backIntent = BotChatIntent.Back,
		)
	}

	private fun handleDownloadFailure(error: Exception) {
		val result = errorDelegate.processNonBlockingError(error)
		val recommended = (result as? NonBlockingErrorProcessResult.NotHandled)?.recommended ?: return
		setEvent(
			when (recommended) {
				DefaultErrorEvent.NoConnection -> BotChatEvent.NoConnection
				DefaultErrorEvent.Default      -> BotChatEvent.Error
			},
		)
	}
}