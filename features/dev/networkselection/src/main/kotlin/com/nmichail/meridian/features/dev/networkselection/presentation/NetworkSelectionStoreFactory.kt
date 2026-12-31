package com.nmichail.meridian.features.dev.networkselection.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.core.network.config.Endpoint
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.GetCurrentEndpointUseCase
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.GetEndpointsUseCase
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.IsMockUseCase
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.SetEndpointUseCase
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.SetMockUseCase
import com.nmichail.meridian.features.dev.networkselection.presentation.NetworkSelectionStore.Intent
import com.nmichail.meridian.features.dev.networkselection.presentation.NetworkSelectionStore.Label
import com.nmichail.meridian.features.dev.networkselection.presentation.NetworkSelectionStore.State
import com.nmichail.meridian.shared.session.domain.usecase.LogoutUseCase
import javax.inject.Inject

class NetworkSelectionStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val getCurrentEndpointUseCase: GetCurrentEndpointUseCase,
	private val getEndpointsUseCase: GetEndpointsUseCase,
	private val setEndpointUseCase: SetEndpointUseCase,
	private val setMockUseCase: SetMockUseCase,
	private val isMockUseCase: IsMockUseCase,
	private val logoutUseCase: LogoutUseCase,
) {

	internal fun create(): NetworkSelectionStore =
		object : NetworkSelectionStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "NetworkSelectionStore",
			initialState = State.Initial,
			bootstrapper = SimpleBootstrapper(Action.Load),
			executorFactory = {
				ExecutorImpl(
					getCurrentEndpointUseCase = getCurrentEndpointUseCase,
					getEndpointsUseCase = getEndpointsUseCase,
					setEndpointUseCase = setEndpointUseCase,
					setMockUseCase = setMockUseCase,
					isMockUseCase = isMockUseCase,
					logoutUseCase = logoutUseCase,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action {
		data object Load : Action
	}

	private sealed interface Msg {
		data class Loaded(
			val endpoints: List<Endpoint>,
			val currentEndpoint: Endpoint,
			val mockState: Boolean,
		) : Msg

		data class EndpointChanged(
			val endpoint: Endpoint,
		) : Msg

		data object MockEnabled : Msg
	}

	private class ExecutorImpl(
		private val getCurrentEndpointUseCase: GetCurrentEndpointUseCase,
		private val getEndpointsUseCase: GetEndpointsUseCase,
		private val setEndpointUseCase: SetEndpointUseCase,
		private val setMockUseCase: SetMockUseCase,
		private val isMockUseCase: IsMockUseCase,
		private val logoutUseCase: LogoutUseCase,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		override fun executeAction(action: Action) {
			when (action) {
				Action.Load -> handleLoad()
			}
		}

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.SetEndpoint -> handleSetEndpoint(intent.endpoint)
				is Intent.SetMock     -> handleSetMock()
				is Intent.Back        -> handleNavigateBack()
			}
		}

		private fun handleLoad() {
			dispatch(
				Msg.Loaded(
					endpoints = getEndpointsUseCase(),
					currentEndpoint = getCurrentEndpointUseCase(),
					mockState = isMockUseCase(),
				),
			)
		}

		private fun handleSetEndpoint(endpoint: Endpoint) {
			if (state() !is State.Content) {
				return
			}

			launchSafe {
				setMockUseCase(false)
				setEndpointUseCase(endpoint)
				dispatch(Msg.EndpointChanged(endpoint))
				handleLogOutAndRestartApp()
			} catch { _ ->
				handleRestartApp()
			}
		}

		private fun handleSetMock() {
			if (state() !is State.Content) {
				return
			}

			launchSafe {
				setMockUseCase(true)
				dispatch(Msg.MockEnabled)
				handleLogOutAndRestartApp()
			} catch { _ ->
				handleRestartApp()
			}
		}

		private suspend fun handleLogOutAndRestartApp() {
			logoutUseCase()
			handleRestartApp()
		}

		private fun handleNavigateBack() {
			publish(Label.NavigateBack)
		}

		private fun handleRestartApp() {
			publish(Label.RestartApp)
		}
	}

	private object ReducerImpl : Reducer<State, Msg> {

		override fun State.reduce(msg: Msg): State =
			when (msg) {
				is Msg.Loaded          -> State.Content(
					endpoints = msg.endpoints,
					currentEndpoint = msg.currentEndpoint,
					mockState = msg.mockState,
				)

				is Msg.EndpointChanged -> {
					val content = this as? State.Content ?: return this

					content.copy(
						mockState = false,
						currentEndpoint = msg.endpoint,
					)
				}

				is Msg.MockEnabled     -> {
					val content = this as? State.Content ?: return this

					content.copy(mockState = true)
				}
			}
	}
}
