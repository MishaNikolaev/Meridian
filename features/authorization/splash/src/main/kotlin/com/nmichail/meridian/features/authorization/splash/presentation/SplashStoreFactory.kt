package com.nmichail.meridian.features.authorization.splash.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.core.navigation.screen.Screen
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.features.authorization.splash.presentation.SplashStore.Intent
import com.nmichail.meridian.features.authorization.splash.presentation.SplashStore.Label
import com.nmichail.meridian.features.authorization.splash.presentation.SplashStore.State
import com.nmichail.meridian.shared.session.domain.usecase.RestoreSessionUseCase
import javax.inject.Inject

class SplashStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val restoreSessionUseCase: RestoreSessionUseCase,
) {

	internal fun create(): SplashStore =
		object : SplashStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "SplashStore",
			initialState = State.Initial,
			executorFactory = {
				ExecutorImpl(
					restoreSessionUseCase = restoreSessionUseCase,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action

	private sealed interface Msg {
		data object LoadStarted : Msg

		data object LoadFailed : Msg
	}

	private class ExecutorImpl(
		private val restoreSessionUseCase: RestoreSessionUseCase,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.LoadInitialData -> handleLoadInitialData(intent.targetScreen)
			}
		}

		private fun handleLoadInitialData(targetScreen: Screen?) {
			if (state() is State.Loading) {
				return
			}

			dispatch(Msg.LoadStarted)

			launchSafe {
				if (restoreSessionUseCase()) {
					handleNavigateToHome(targetScreen ?: Screen.SCREEN_HOME)
				} else {
					handleNavigateToSignIn()
				}
			} catch ::handleRestoreFailure
		}

		private fun handleRestoreFailure(error: Exception) {
			dispatch(Msg.LoadFailed)
			handleNavigateToSignIn()
		}

		private fun handleNavigateToHome(targetScreen: Screen) {
			publish(Label.NavigateToHome(targetScreen))
		}

		private fun handleNavigateToSignIn() {
			publish(Label.NavigateToSignIn)
		}
	}

	private object ReducerImpl : Reducer<State, Msg> {

		override fun State.reduce(msg: Msg): State =
			when (msg) {
				Msg.LoadStarted -> State.Loading
				Msg.LoadFailed  -> State.Error
			}
	}
}