package com.nmichail.meridian.features.bots.presentation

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
	private val router: BotsRouter,
) : BaseViewModel<BotCardState, BotCardIntent, Nothing>() {

	override fun initState(): BotCardState = BotCardState.Initial

	override fun applyIntent(intent: BotCardIntent) {
		when (intent) {
			BotCardIntent.Load            -> handleLoad()
			BotCardIntent.Back            -> router.navigateBack()
			BotCardIntent.Start           -> handleStart()
			is BotCardIntent.Command      -> handleCommand(intent.command)
		}
	}

	private fun handleLoad() {
		if (state.value is BotCardState.Loading || state.value is BotCardState.Content) {
			return
		}

		setState(BotCardState.Loading)

		launchTry {
			val card = loadBotCardUseCase()
			setState(
				BotCardState.Content(
					title = card.title,
					subtitle = card.subtitle,
					description = card.description,
					started = card.started,
					repository = card.repository,
					commands = card.commands,
					starting = false,
				),
			)
		} catch ::handleLoadFailure
	}

	private fun handleStart() {
		val current = state.value as? BotCardState.Content ?: return
		if (current.starting) {
			return
		}

		if (current.started) {
			router.navigateBack()
			return
		}

		setState(current.copy(starting = true))

		launchTry {
			startBotUseCase()
			setState(current.copy(started = true, starting = false))
			router.navigateBack()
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
				startBotUseCase()
			}

			sendBotMessageUseCase(command)
			setState(current.copy(started = true, starting = false))
			router.navigateBack()
		} catch { error ->
			setState(current.copy(starting = false))
			handleActionFailure(error)
		}
	}

	private fun handleLoadFailure(error: Exception) {
		val result = errorDelegate.processBlockingError(
			exception = error,
			retryIntent = BotCardIntent.Load,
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