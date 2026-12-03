package com.nmichail.meridian.navigation.router.calls

import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceRouter
import com.nmichail.meridian.ui.call.getConferenceScreen
import javax.inject.Inject

class ConferenceRouterImpl @Inject constructor(
	private val router: GlobalRouter,
) : ConferenceRouter {

	override fun openConference(code: String) {
		router.navigateTo(getConferenceScreen(code))
	}

	override fun closeConference() {
		router.navigateBack()
	}
}
