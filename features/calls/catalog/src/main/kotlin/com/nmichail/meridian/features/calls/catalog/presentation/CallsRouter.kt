package com.nmichail.meridian.features.calls.catalog.presentation

interface CallsRouter {
	fun openForm()

	fun openConference(code: String, title: String, photoId: String)

	fun closeConference()

	fun navigateBack()

	fun navigateToCall(chatId: String, title: String, personId: String, video: Boolean)
}