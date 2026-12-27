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
		if (chatId in LIVE_BOT_CHATS) {
			router.navigateTo(
				getBotChatScreen(
					botId = Bot(bot = chatId.removePrefix("bot:")).bot,
					messageId = focusedMessageId.orEmpty(),
				),
			)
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

private val LIVE_BOT_CHATS = setOf(
	"bot:review",
	"bot:jira",
	"bot:vacation",
	"bot:conference",
	"bot:recordings",
)