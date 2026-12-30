package com.nmichail.meridian.features.authorization.splash.presentation

import com.nmichail.meridian.core.navigation.screen.Screen

interface SplashRouter {

	fun navigateToHome(targetScreen: Screen)

	fun navigateToSignIn()
}