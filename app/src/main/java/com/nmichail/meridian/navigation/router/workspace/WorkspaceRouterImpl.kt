package com.nmichail.meridian.navigation.router.workspace

import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.features.authorization.signin.presentation.getSignInScreen
import com.nmichail.meridian.features.authorization.workspace.presentation.WorkspaceRouter
import com.nmichail.meridian.features.dev.networkselection.presentation.getNetworkSelectionScreen
import com.nmichail.meridian.di.ChatSessionHolder
import com.nmichail.meridian.ui.host.getMainHostScreen
import javax.inject.Inject

class WorkspaceRouterImpl @Inject constructor(
	private val router: GlobalRouter,
) : WorkspaceRouter {

	override fun navigateToHome() {
		if (ChatSessionHolder.current() == null) {
			return
		}
		router.newRootScreen(getMainHostScreen())
	}

	override fun navigateToSignIn() {
		router.navigateTo(getSignInScreen())
	}

	override fun navigateToNetworkSelection() {
		router.navigateTo(getNetworkSelectionScreen())
	}

	override fun navigateBack() {
		router.navigateBack()
	}
}