package com.nmichail.meridian.features.authorization.splash.presentation

import com.nmichail.meridian.core.navigation.screen.Screen
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.shared.session.domain.usecase.RestoreSessionUseCase
import javax.inject.Inject

class SplashViewModel @Inject constructor(
	private val restoreSessionUseCase: RestoreSessionUseCase,
	private val router: SplashRouter,
) : BaseViewModel<SplashState, SplashIntent, Nothing>() {

	override fun initState(): SplashState = SplashState.Initial

	override fun applyIntent(intent: SplashIntent) {
		when (intent) {
			is SplashIntent.LoadInitialData -> handleLoadInitialData(intent.targetScreen)
		}
	}

	private fun handleLoadInitialData(targetScreen: Screen?) {
		launchTry {
			if (restoreSessionUseCase()) {
				router.navigateToHome(targetScreen ?: Screen.SCREEN_HOME)
			} else {
				router.navigateToSignIn()
			}
		} catch ::handleRestoreFailure
	}

	private fun handleRestoreFailure(error: Exception) {
		router.navigateToSignIn()
	}
}