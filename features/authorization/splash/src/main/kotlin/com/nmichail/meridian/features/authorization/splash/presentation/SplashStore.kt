package com.nmichail.meridian.features.authorization.splash.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.nmichail.meridian.core.navigation.screen.Screen

interface SplashStore : Store<SplashStore.Intent, SplashStore.State, SplashStore.Label> {

	sealed interface Intent {
		data class LoadInitialData(
			val targetScreen: Screen?,
		) : Intent
	}

	sealed interface State {
		data object Initial : State

		data object Loading : State

		data object Error : State
	}

	sealed interface Label {
		data class NavigateToHome(
			val targetScreen: Screen,
		) : Label

		data object NavigateToSignIn : Label
	}
}
