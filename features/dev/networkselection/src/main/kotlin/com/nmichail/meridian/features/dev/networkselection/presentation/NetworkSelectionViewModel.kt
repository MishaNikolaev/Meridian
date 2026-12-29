package com.nmichail.meridian.features.dev.networkselection.presentation

import com.nmichail.meridian.core.network.config.Endpoint
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.GetCurrentEndpointUseCase
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.GetEndpointsUseCase
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.IsMockUseCase
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.SetEndpointUseCase
import com.nmichail.meridian.features.dev.networkselection.domain.usecase.SetMockUseCase
import com.nmichail.meridian.shared.session.domain.usecase.LogoutUseCase
import javax.inject.Inject

class NetworkSelectionViewModel @Inject constructor(
	private val getCurrentEndpointUseCase: GetCurrentEndpointUseCase,
	private val getEndpointsUseCase: GetEndpointsUseCase,
	private val setEndpointUseCase: SetEndpointUseCase,
	private val setMockUseCase: SetMockUseCase,
	private val isMockUseCase: IsMockUseCase,
	private val logoutUseCase: LogoutUseCase,
	private val router: NetworkSelectionRouter,
) : BaseViewModel<NetworkSelectionState, NetworkSelectionIntent, Nothing>() {

	override fun initState(): NetworkSelectionState = NetworkSelectionState(
		endpoints = getEndpointsUseCase(),
		currentEndpoint = getCurrentEndpointUseCase(),
		mockState = isMockUseCase(),
	)

	override fun applyIntent(intent: NetworkSelectionIntent) {
		when (intent) {
			is NetworkSelectionIntent.NavigateBack -> handleNavigateBack()
			is NetworkSelectionIntent.SetMock      -> handleSetMock()
			is NetworkSelectionIntent.SetEndpoint  -> handleSetEndpoint(intent.endpoint)
		}
	}

	private fun handleSetEndpoint(endpoint: Endpoint) {
		launchTry {
			val state = state.value
			setMockUseCase(false)
			setEndpointUseCase(endpoint)
			setState(
				state.copy(
					mockState = false,
					currentEndpoint = endpoint,
				),
			)
			logOutAndRestartApp()
		} catch { _ ->
			router.restartApp()
		}
	}

	private fun handleSetMock() {
		launchTry {
			val state = state.value
			setMockUseCase(true)
			setState(
				state.copy(
					mockState = true,
				),
			)
			logOutAndRestartApp()
		} catch { _ ->
			router.restartApp()
		}
	}

	private suspend fun logOutAndRestartApp() {
		logoutUseCase()
		router.restartApp()
	}

	private fun handleNavigateBack() {
		router.navigateBack()
	}
}