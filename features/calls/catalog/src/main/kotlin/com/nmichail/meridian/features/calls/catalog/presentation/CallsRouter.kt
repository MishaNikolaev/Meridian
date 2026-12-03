package com.nmichail.meridian.features.calls.catalog.presentation

interface CallsRouter {
	fun openConference(code: String, title: String)

	fun closeConference()

	fun navigateBack()
}