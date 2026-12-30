package com.nmichail.meridian.navigation.router.main

import com.nmichail.meridian.core.navigation.screen.Screen

interface MainRouter {

	fun navigateToHome(targetScreen: Screen = Screen.SCREEN_HOME)

	fun navigateToSignIn()

	fun navigateToSplash(targetScreen: Screen?)
}