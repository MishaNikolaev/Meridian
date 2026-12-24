package com.nmichail.meridian.navigation.router.notifications

import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.di.ChatSessionHolder
import com.nmichail.meridian.features.bots.presentation.getBotChatScreen
import com.nmichail.meridian.features.calls.ring.RingRouter
import com.nmichail.meridian.features.conversation.presentation.getConversationScreen
import com.nmichail.meridian.features.notifications.presentation.NotificationsRouter
import com.nmichail.meridian.shared.bots.domain.entity.Bot
import javax.inject.Inject

class NotificationsRouterImpl @Inject constructor(
	private val router: GlobalRouter,
	private val ringRouter: RingRouter,
) : NotificationsRouter {

	override fun navigateBack() {
		router.navigateBack()
	}

	override fun openConversation(
		chatId: String,
		title: String,
		corporate: Boolean,
		personId: String,
		rootMessageId: String?,
		focusedMessageId: String?,
	) {
		if (ChatSessionHolder.current() == null) {
			return
		}
		if (chatId == "bot:review") {
			router.navigateTo(getBotChatScreen(botId = Bot(bot = "review").bot, messageId = focusedMessageId.orEmpty()))
			return
		}
		if (chatId == "bot:jira") {
			router.navigateTo(getBotChatScreen(botId = Bot(bot = "jira").bot, messageId = focusedMessageId.orEmpty()))
			return
		}
		if (chatId == "bot:vacation") {
			router.navigateTo(getBotChatScreen(botId = Bot(bot = "vacation").bot, messageId = focusedMessageId.orEmpty()))
			return
		}
		if (chatId == "bot:conference") {
			router.navigateTo(getBotChatScreen(botId = Bot(bot = "conference").bot, messageId = focusedMessageId.orEmpty()))
			return
		}
		router.navigateTo(
			getConversationScreen(
				chatId = chatId,
				title = title,
				corporate = corporate,
				messageId = rootMessageId,
				personId = personId,
				focusedMessageId = focusedMessageId,
			),
		)
	}

	override fun openIncomingCall(
		chatId: String,
		title: String,
		personId: String,
		callId: String,
		video: Boolean,
	) {
		if (ChatSessionHolder.current() == null || callId.isBlank()) {
			return
		}
		ringRouter.openIncoming(
			chatId = chatId,
			title = title,
			personId = personId,
			callId = callId,
			video = video,
			accepted = false,
		)
	}
}