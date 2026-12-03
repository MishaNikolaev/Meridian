package com.nmichail.meridian.features.calls.catalog.presentation

interface CallsRouter {
	fun openConference(code: String)

	fun closeConference()

	fun navigateBack()
}