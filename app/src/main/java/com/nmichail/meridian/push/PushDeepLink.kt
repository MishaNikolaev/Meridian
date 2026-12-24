package com.nmichail.meridian.push

import android.content.Intent
import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.features.bots.presentation.getBotChatScreen
import com.nmichail.meridian.features.calls.ring.presentation.RingIntent
import com.nmichail.meridian.features.calls.ring.presentation.RingViewModel
import com.nmichail.meridian.features.conversation.presentation.getConversationScreen
import com.nmichail.meridian.features.push.domain.entity.PushType
import com.nmichail.meridian.features.push.presentation.ui.PushExtras
import com.nmichail.meridian.shared.bots.domain.entity.Bot

internal fun applyPushDeepLink(
	intent: Intent,
	globalRouter: GlobalRouter,
	ringModel: RingViewModel,
	openedCallId: String = "",
) {
	val type = intent.getStringExtra(PushExtras.EXTRA_PUSH_TYPE).orEmpty()
	val chatId = intent.getStringExtra(PushExtras.EXTRA_CHAT_ID).orEmpty()
	if (chatId.isEmpty()) {
		return
	}

	val messageId = intent.getStringExtra(PushExtras.EXTRA_MESSAGE_ID).orEmpty()
	if (chatId == "bot:review") {
		globalRouter.navigateTo(getBotChatScreen(botId = Bot(bot = "review").bot, messageId = messageId))
		return
	}

	if (chatId == "bot:jira") {
		globalRouter.navigateTo(getBotChatScreen(botId = Bot(bot = "jira").bot, messageId = messageId))
		return
	}

	if (chatId == "bot:vacation") {
		globalRouter.navigateTo(getBotChatScreen(botId = Bot(bot = "vacation").bot, messageId = messageId))
		return
	}

	if (chatId == "bot:conference") {
		globalRouter.navigateTo(getBotChatScreen(botId = Bot(bot = "conference").bot, messageId = messageId))
		return
	}

	val title = intent.getStringExtra(PushExtras.EXTRA_CHAT_TITLE).orEmpty()
	val personId = intent.getStringExtra(PushExtras.EXTRA_PERSON_ID).orEmpty()
	val corporate = intent.getBooleanExtra(PushExtras.EXTRA_CORPORATE, false)
	val threadRoot = intent.getStringExtra(PushExtras.EXTRA_THREAD_ROOT).orEmpty()
	val callId = intent.getStringExtra(PushExtras.EXTRA_CALL_ID).orEmpty()
	val video = intent.getBooleanExtra(PushExtras.EXTRA_VIDEO, false)
	val state = intent.getStringExtra(PushExtras.EXTRA_STATE).orEmpty()

	when (type) {
		PushType.CALL.name -> openCallPush(
			globalRouter = globalRouter,
			ringModel = ringModel,
			openedCallId = openedCallId,
			callId = callId,
			chatId = chatId,
			title = title,
			personId = personId,
			corporate = corporate,
			video = video,
			state = state,
		)

		else -> {
			val openPersonId = if (type == PushType.GROUP.name) "" else personId
			val openCorporate = corporate || type == PushType.GROUP.name
			globalRouter.navigateTo(
				getConversationScreen(
					chatId = chatId,
					title = title,
					corporate = openCorporate,
					messageId = threadRoot.ifBlank { null },
					personId = openPersonId,
					focusedMessageId = messageId.ifBlank { null },
				),
			)
		}
	}
}

private fun openCallPush(
	globalRouter: GlobalRouter,
	ringModel: RingViewModel,
	openedCallId: String,
	callId: String,
	chatId: String,
	title: String,
	personId: String,
	corporate: Boolean,
	video: Boolean,
	state: String,
) {
	if (callId.isEmpty()) {
		return
	}
	if (state.isNotBlank() && state != "RINGING") {
		globalRouter.navigateTo(
			getConversationScreen(
				chatId = chatId,
				title = title,
				corporate = corporate && personId.isBlank(),
				personId = personId,
			),
		)
		return
	}
	if (callId == openedCallId) {
		return
	}
	ringModel.applyIntent(
		RingIntent.Open(
			callId = callId,
			chatId = chatId,
			title = title,
			personId = personId,
			video = video,
			accepted = false,
		),
	)
}