package com.nmichail.meridian.features.bots.presentation

interface BotsRouter {

	fun navigateToChat(botId: String)

	fun navigateToCard(botId: String)

	fun navigateBack()
}