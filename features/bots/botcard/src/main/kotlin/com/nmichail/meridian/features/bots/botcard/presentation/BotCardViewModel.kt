package com.nmichail.meridian.features.bots.botcard.presentation

import com.nmichail.meridian.core.network.error.presentation.BlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.shared.bots.domain.usecase.LoadBotCardUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.SendBotMessageUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.StartBotUseCase
import javax.inject.Inject

class BotCardViewModel @Inject constructor(
	private val loadBotCardUseCase: LoadBotCardUseCase,
	private val startBotUseCase: StartBotUseCase,
	private val sendBotMessageUseCase: SendBotMessageUseCase,
	private val errorDelegate: ErrorDelegate,
	private val router: BotCardRouter,
) : BaseViewModel<BotCardState, BotCardIntent, Nothing>() {

	override fun initState(): BotCardState = BotCardState.Initial

	override fun applyIntent(intent: BotCardIntent) {
		when (intent) {
			is BotCardIntent.Load    -> handleLoad(intent)
			is BotCardIntent.Back    -> handleNavigateBack()
			is BotCardIntent.Start   -> handleStart()
			is BotCardIntent.Command -> handleCommand(intent.command)
		}
	}

	private fun handleLoad(load: BotCardIntent.Load) {
		if (state.value is BotCardState.Loading || state.value is BotCardState.Content) {
			return
		}

		setState(BotCardState.Loading)

		launchTry {
			val card = loadBotCardUseCase(load.botId)
			setState(
				BotCardState.Content(
					title = card.title,
					subtitle = card.subtitle,
					description = card.description,
					started = card.started,
					repository = card.repository,
					commands = card.commands,
					starting = false,
					botId = load.botId,
				),
			)
		} catch { error ->
			handleLoadFailure(error, load.botId)
		}
	}

	private fun handleStart() {
		val current = state.value as? BotCardState.Content ?: return
		if (current.starting) {
			return
		}

		if (current.started) {
			handleNavigateBack()
			return
		}

		setState(current.copy(starting = true))

		launchTry {
			startBotUseCase(current.botId)
			setState(current.copy(started = true, starting = false))
			handleNavigateBack()
		} catch { error ->
			setState(current.copy(starting = false))
			handleActionFailure(error)
		}
	}

	private fun handleCommand(command: String) {
		val current = state.value as? BotCardState.Content ?: return
		if (current.starting) {
			return
		}

		setState(current.copy(starting = true))

		launchTry {
			if (!current.started) {
				startBotUseCase(current.botId)
			}

			sendBotMessageUseCase(current.botId, command)
			setState(current.copy(started = true, starting = false))
			handleNavigateBack()
		} catch { error ->
			setState(current.copy(starting = false))
			handleActionFailure(error)
		}
	}

	private fun handleNavigateBack() {
		router.navigateBack()
	}

	private fun handleLoadFailure(error: Exception, botId: String) {
		val result = errorDelegate.processBlockingError(
			exception = error,
			retryIntent = BotCardIntent.Load(botId),
			backIntent = BotCardIntent.Back,
		)

		if (result is BlockingErrorProcessResult.Handled) {
			return
		}

		setState(BotCardState.Error(message = error.userMessage()))
	}

	private fun handleActionFailure(error: Exception) {
		errorDelegate.processBlockingError(
			exception = error,
			retryIntent = BotCardIntent.Start,
			backIntent = BotCardIntent.Back,
		)
	}
}