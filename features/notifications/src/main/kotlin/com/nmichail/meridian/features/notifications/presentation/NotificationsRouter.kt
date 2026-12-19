package com.nmichail.meridian.features.notifications.presentation

interface NotificationsRouter {

	fun navigateBack()

	fun openConversation(
		chatId: String,
		title: String,
		corporate: Boolean,
		personId: String,
		rootMessageId: String?,
		focusedMessageId: String?,
	)

	fun openIncomingCall(
		chatId: String,
		title: String,
		personId: String,
		callId: String,
		video: Boolean,
	)
}