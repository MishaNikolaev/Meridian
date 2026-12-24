package com.nmichail.meridian.features.bots.presentation

interface BotsRouter {

	fun navigateToChat(botId: String)

	fun navigateToCard(botId: String)

	fun navigateBack()

	fun openLink(url: String)

	fun openConference(code: String, title: String)

	fun navigateToPerson(userId: String, corporate: Boolean)
}