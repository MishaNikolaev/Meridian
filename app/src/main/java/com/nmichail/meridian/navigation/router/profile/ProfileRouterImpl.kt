package com.nmichail.meridian.navigation.router.profile

import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.features.authorization.workspace.presentation.getWorkspaceScreen
import com.nmichail.meridian.features.profile.presentation.ProfileRouter
import com.nmichail.meridian.features.person.presentation.getPersonScreen
import com.nmichail.meridian.features.dev.networkselection.presentation.getNetworkSelectionScreen
import com.nmichail.meridian.features.profile.about.presentation.getAboutScreen
import com.nmichail.meridian.features.profile.busy.presentation.getBusyScreen
import javax.inject.Inject

class ProfileRouterImpl @Inject constructor(
	private val router: GlobalRouter,
) : ProfileRouter {

	override fun navigateToWorkspace() {
		router.newRootScreen(getWorkspaceScreen())
	}

	override fun navigateToAbout() {
		router.navigateTo(getAboutScreen())
	}

	override fun navigateToBusy() {
		router.navigateTo(getBusyScreen())
	}

	override fun navigateToNetworkSelection() {
		router.navigateTo(getNetworkSelectionScreen())
	}

	override fun navigateToPerson(userId: String) {
		router.navigateTo(
			getPersonScreen(
				userId = userId,
				corporate = true,
			),
		)
	}

	override fun navigateBack() {
		router.navigateBack()
	}

	override fun navigateToUrl(url: String) {
		router.openLink(url)
	}
}
