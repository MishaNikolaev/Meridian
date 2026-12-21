package com.nmichail.meridian.features.bots.presentation

import com.nmichail.meridian.core.network.error.presentation.BlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.shared.bots.domain.entity.BotMessage
import com.nmichail.meridian.shared.bots.domain.usecase.ActBotMessageUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.LoadBotMessagesUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.SendBotMessageUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.StartBotUseCase
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

class BotChatViewModel @Inject constructor(
	private val startBotUseCase: StartBotUseCase,
	private val loadBotMessagesUseCase: LoadBotMessagesUseCase,
	private val sendBotMessageUseCase: SendBotMessageUseCase,
	private val actBotMessageUseCase: ActBotMessageUseCase,
	private val errorDelegate: ErrorDelegate,
	private val router: BotsRouter,
) : BaseViewModel<BotChatState, BotChatIntent, BotChatEvent>() {

	private var pollJob: Job? = null

	override fun initState(): BotChatState = BotChatState.Initial

	override fun applyIntent(intent: BotChatIntent) {
		when (intent) {
			BotChatIntent.Load       -> handleLoad()
			BotChatIntent.Back       -> router.navigateBack()
			BotChatIntent.OpenCard   -> router.navigateToCard()
			is BotChatIntent.Draft   -> handleDraft(intent.text)
			BotChatIntent.Send       -> handleSend()
			is BotChatIntent.Action  -> handleAction(intent)
		}
	}

	private fun handleLoad() {
		if (state.value is BotChatState.Loading) {
			return
		}

		if (state.value is BotChatState.Initial || state.value is BotChatState.Error) {
			setState(BotChatState.Loading)
		}

		launchTry {
			startBotUseCase()
			handlePublish(loadBotMessagesUseCase())
			handlePoll()
		} catch ::handleLoadFailure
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
			sendBotMessageUseCase(text)
			handlePublish(loadBotMessagesUseCase(), draft = "")
		} catch { error ->
			val latest = state.value as? BotChatState.Content ?: return@catch
			setState(latest.copy(sending = false))
			handleActionFailure(error)
		}
	}

	private fun handleAction(intent: BotChatIntent.Action) {
		if (intent.action == "open" && intent.url.isNotBlank()) {
			setEvent(BotChatEvent.OpenUrl(intent.url))
			return
		}

		launchTry {
			actBotMessageUseCase(intent.messageId, intent.action)
			handlePublish(loadBotMessagesUseCase())
			if (intent.action == "open") {
				val url = (state.value as? BotChatState.Content)?.messages?.lastOrNull()?.url.orEmpty()
				if (url.isNotBlank()) {
					setEvent(BotChatEvent.OpenUrl(url))
				}
			}
		} catch ::handleActionFailure
	}

	private fun handlePoll() {
		if (pollJob?.isActive == true) {
			return
		}
		pollJob = launchTry {
			while (true) {
				delay(timeMillis = 3_000L)
				try {
					val messages = loadBotMessagesUseCase()
					val current = state.value as? BotChatState.Content
					if (current != null && current.messages != messages) {
						setState(current.copy(messages = messages))
					}
				} catch (error: CancellationException) {
					throw error
				} catch (_: Exception) {
				}
			}
		} catch { _ ->
			// ignored
		}
	}

	private fun handlePublish(messages: List<BotMessage>, draft: String? = null) {
		val current = state.value as? BotChatState.Content
		setState(
			BotChatState.Content(
				messages = messages,
				draft = draft ?: current?.draft.orEmpty(),
				sending = false,
			),
		)
	}

	private fun handleLoadFailure(error: Exception) {
		val result = errorDelegate.processBlockingError(
			exception = error,
			retryIntent = BotChatIntent.Load,
			backIntent = BotChatIntent.Back,
		)

		if (result is BlockingErrorProcessResult.Handled) {
			return
		}

		setState(BotChatState.Error(message = error.userMessage()))
	}

	private fun handleActionFailure(error: Exception) {
		errorDelegate.processBlockingError(
			exception = error,
			retryIntent = BotChatIntent.Load,
			backIntent = BotChatIntent.Back,
		)
	}
}