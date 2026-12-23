package com.nmichail.meridian.navigation.router.bots

import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.features.bots.presentation.BotsRouter
import com.nmichail.meridian.features.bots.presentation.getBotCardScreen
import com.nmichail.meridian.features.bots.presentation.getBotChatScreen
import javax.inject.Inject

class BotsRouterImpl @Inject constructor(
	private val router: GlobalRouter,
) : BotsRouter {

	override fun navigateToChat(botId: String) {
		router.navigateTo(getBotChatScreen(botId = botId, messageId = ""))
	}

	override fun navigateToCard(botId: String) {
		router.navigateTo(getBotCardScreen(botId))
	}

	override fun navigateBack() {
		router.navigateBack()
	}
}