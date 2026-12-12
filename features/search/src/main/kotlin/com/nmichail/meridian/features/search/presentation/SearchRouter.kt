package com.nmichail.meridian.features.search.presentation

interface SearchRouter {

	fun navigateBack()

	fun navigateToConversation(
		chatId: String,
		title: String,
		corporate: Boolean,
		personId: String,
	)

	fun navigateToPerson(userId: String, corporate: Boolean)

	fun navigateToAccount(id: String, name: String, phone: String, photo: String)
}