package com.nmichail.meridian.features.profile.presentation

interface ProfileRouter {

	fun navigateToWorkspace()

	fun navigateToAbout()

	fun navigateToBusy()

	fun navigateToNetworkSelection()

	fun navigateToPerson(userId: String)

	fun navigateBack()

	fun navigateToUrl(url: String)
}
