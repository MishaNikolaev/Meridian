package com.nmichail.meridian.features.authorization.splash.presentation

import com.nmichail.meridian.core.navigation.screen.Screen

sealed interface SplashIntent {

	data class LoadInitialData(
		val targetScreen: Screen?,
	) : SplashIntent
}