package com.nmichail.meridian.navigation.router.bots

import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.features.bots.presentation.BotsRouter
import com.nmichail.meridian.features.bots.presentation.getBotCardScreen
import com.nmichail.meridian.features.bots.presentation.getBotChatScreen
import javax.inject.Inject

class BotsRouterImpl @Inject constructor(
	private val router: GlobalRouter,
) : BotsRouter {

	override fun navigateToChat() {
		router.navigateTo(getBotChatScreen())
	}

	override fun navigateToCard() {
		router.navigateTo(getBotCardScreen())
	}

	override fun navigateBack() {
		router.navigateBack()
	}
}