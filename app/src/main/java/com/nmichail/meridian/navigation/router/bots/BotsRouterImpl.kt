package com.nmichail.meridian.navigation.router.bots

import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.features.bots.botcard.presentation.BotCardRouter
import com.nmichail.meridian.features.bots.botcard.presentation.getBotCardScreen
import com.nmichail.meridian.features.bots.presentation.BotsRouter
import com.nmichail.meridian.features.bots.presentation.getBotChatScreen
import com.nmichail.meridian.features.person.presentation.getPersonScreen
import com.nmichail.meridian.ui.call.getConferenceScreen
import javax.inject.Inject

class BotsRouterImpl @Inject constructor(
	private val router: GlobalRouter,
) : BotsRouter, BotCardRouter {

	override fun navigateToChat(botId: String) {
		router.navigateTo(getBotChatScreen(botId = botId, messageId = ""))
	}

	override fun navigateToCard(botId: String) {
		router.navigateTo(getBotCardScreen(botId))
	}

	override fun navigateBack() {
		router.navigateBack()
	}

	override fun openLink(url: String) {
		router.openLink(url)
	}

	override fun openConference(code: String, title: String) {
		router.navigateTo(getConferenceScreen(code, title, ""))
	}

	override fun navigateToPerson(userId: String, corporate: Boolean) {
		router.navigateTo(getPersonScreen(userId = userId, corporate = corporate))
	}
}