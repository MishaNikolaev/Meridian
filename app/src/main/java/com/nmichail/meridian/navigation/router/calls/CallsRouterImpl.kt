package com.nmichail.meridian.navigation.router.calls

import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.features.calls.catalog.presentation.CallsRouter
import com.nmichail.meridian.features.calls.catalog.presentation.getConferenceFormScreen
import com.nmichail.meridian.ui.call.getConferenceScreen
import javax.inject.Inject

class CallsRouterImpl @Inject constructor(
	private val router: GlobalRouter,
) : CallsRouter {

	override fun openForm() {
		router.navigateTo(getConferenceFormScreen())
	}

	override fun openConference(code: String, title: String, photoId: String) {
		router.replace(getConferenceScreen(code, title, photoId))
	}

	override fun closeConference() {
		router.navigateBack()
	}

	override fun navigateBack() {
		router.navigateBack()
	}
}
