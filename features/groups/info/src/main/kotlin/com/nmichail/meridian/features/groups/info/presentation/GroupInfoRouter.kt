package com.nmichail.meridian.features.groups.info.presentation

interface GroupInfoRouter {

	fun navigateBack()

	fun exitChat()

	fun navigateToEdit(
		chatId: String,
		title: String,
		description: String,
	)

	fun navigateToPerson(
		userId: String,
		corporate: Boolean,
	)

	fun navigateToMessage(
		chatId: String,
		title: String,
		corporate: Boolean,
		messageId: String,
		rootId: String?,
	)

	fun navigateToCall(
		chatId: String,
		title: String,
		video: Boolean,
	)

	fun navigateToPlan(
		chatId: String,
		title: String,
		corporate: Boolean,
	)

	fun navigateToConversation(
		chatId: String,
		title: String,
		corporate: Boolean,
	)
}
