package com.nmichail.meridian.features.bots.botcard.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.core.network.error.presentation.BlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.features.bots.botcard.presentation.BotCardStore.Intent
import com.nmichail.meridian.features.bots.botcard.presentation.BotCardStore.Label
import com.nmichail.meridian.features.bots.botcard.presentation.BotCardStore.State
import com.nmichail.meridian.shared.bots.domain.entity.BotCommand
import com.nmichail.meridian.shared.bots.domain.usecase.LoadBotCardUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.SendBotMessageUseCase
import com.nmichail.meridian.shared.bots.domain.usecase.StartBotUseCase
import javax.inject.Inject

class BotCardStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val loadBotCardUseCase: LoadBotCardUseCase,
	private val startBotUseCase: StartBotUseCase,
	private val sendBotMessageUseCase: SendBotMessageUseCase,
	private val errorDelegate: ErrorDelegate,
) {

	internal fun create(): BotCardStore =
		object : BotCardStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "BotCardStore",
			initialState = State.Initial,
			executorFactory = {
				ExecutorImpl(
					loadBotCardUseCase = loadBotCardUseCase,
					startBotUseCase = startBotUseCase,
					sendBotMessageUseCase = sendBotMessageUseCase,
					errorDelegate = errorDelegate,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action

	private sealed interface Msg {
		data object LoadStarted : Msg

		data class Loaded(
			val title: String,
			val subtitle: String,
			val description: String,
			val started: Boolean,
			val repository: String,
			val commands: List<BotCommand>,
			val botId: String,
		) : Msg

		data class LoadFailed(
			val botId: String,
			val message: Int,
		) : Msg

		data class StartingChanged(
			val starting: Boolean,
		) : Msg

		data object Started : Msg
	}

	private class ExecutorImpl(
		private val loadBotCardUseCase: LoadBotCardUseCase,
		private val startBotUseCase: StartBotUseCase,
		private val sendBotMessageUseCase: SendBotMessageUseCase,
		private val errorDelegate: ErrorDelegate,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.Load    -> handleLoad(intent.botId)
				is Intent.Back    -> handleNavigateBack()
				is Intent.Start   -> handleStart()
				is Intent.Command -> handleCommand(intent.command)
			}
		}

		private fun handleLoad(botId: String) {
			if (state() is State.Loading || state() is State.Content) {
				return
			}

			dispatch(Msg.LoadStarted)

			launchSafe {
				val card = loadBotCardUseCase(botId)
				dispatch(
					Msg.Loaded(
						title = card.title,
						subtitle = card.subtitle,
						description = card.description,
						started = card.started,
						repository = card.repository,
						commands = card.commands,
						botId = botId,
					),
				)
			} catch { error ->
				handleLoadFailure(error, botId)
			}
		}

		private fun handleStart() {
			val content = state() as? State.Content ?: return
			if (content.starting) {
				return
			}

			if (content.started) {
				handleNavigateBack()
				return
			}

			dispatch(Msg.StartingChanged(starting = true))

			launchSafe {
				startBotUseCase(content.botId)
				dispatch(Msg.Started)
				handleNavigateBack()
			} catch { error ->
				handleActionFailure(error)
			}
		}

		private fun handleCommand(command: String) {
			val content = state() as? State.Content ?: return
			if (content.starting) {
				return
			}

			dispatch(Msg.StartingChanged(starting = true))

			launchSafe {
				if (!content.started) {
					startBotUseCase(content.botId)
				}

				sendBotMessageUseCase(content.botId, command)
				dispatch(Msg.Started)
				handleNavigateBack()
			} catch { error ->
				handleActionFailure(error)
			}
		}

		private fun handleNavigateBack() {
			publish(Label.NavigateBack)
		}

		private fun handleLoadFailure(error: Exception, botId: String) {
			val result = errorDelegate.processBlockingError(
				exception = error,
				retryIntent = Intent.Load(botId),
				backIntent = Intent.Back,
			)

			if (result is BlockingErrorProcessResult.Handled) {
				return
			}

			dispatch(
				Msg.LoadFailed(
					botId = botId,
					message = error.userMessage(),
				),
			)
		}

		private fun handleActionFailure(error: Exception) {
			dispatch(Msg.StartingChanged(starting = false))
			errorDelegate.processBlockingError(
				exception = error,
				retryIntent = Intent.Start,
				backIntent = Intent.Back,
			)
		}
	}

	private object ReducerImpl : Reducer<State, Msg> {

		override fun State.reduce(msg: Msg): State =
			when (msg) {
				is Msg.LoadStarted     -> State.Loading

				is Msg.Loaded          -> State.Content(
					title = msg.title,
					subtitle = msg.subtitle,
					description = msg.description,
					started = msg.started,
					repository = msg.repository,
					commands = msg.commands,
					starting = false,
					botId = msg.botId,
				)

				is Msg.LoadFailed      -> State.Error(
					botId = msg.botId,
					message = msg.message,
				)

				is Msg.StartingChanged -> {
					val content = this as? State.Content ?: return this

					content.copy(starting = msg.starting)
				}

				is Msg.Started         -> {
					val content = this as? State.Content ?: return this

					content.copy(
						started = true,
						starting = false,
					)
				}
			}
	}
}
