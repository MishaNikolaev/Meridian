package com.nmichail.meridian.navigation.router.group

import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.di.ChatSessionHolder
import com.nmichail.meridian.features.conversation.presentation.getConversationScreen
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoRouter
import com.nmichail.meridian.features.groups.plan.presentation.PlanRouter
import com.nmichail.meridian.features.groups.plan.presentation.getPlanScreen
import com.nmichail.meridian.features.groups.presentation.GroupRouter
import com.nmichail.meridian.features.groups.presentation.getGroupEditScreen
import com.nmichail.meridian.features.person.presentation.getPersonScreen
import com.nmichail.meridian.features.calls.personal.presentation.getCallScreen
import javax.inject.Inject

class GroupRouterImpl @Inject constructor(
	private val router: GlobalRouter,
) : GroupRouter, GroupInfoRouter, PlanRouter {
	override fun navigateToConversation(
		chatId: String,
		title: String,
		corporate: Boolean,
		personId: String,
	) {
		if (ChatSessionHolder.current() == null) {
			return
		}
		router.navigateTo(
			getConversationScreen(
				chatId = chatId,
				title = title,
				corporate = corporate,
				personId = personId,
			),
		)
	}

	override fun navigateBack() {
		router.navigateBack()
	}

	override fun exitChat() {
		router.navigateBack()
		router.navigateBack()
	}

	override fun navigateToEdit(chatId: String, title: String, description: String) {
		if (ChatSessionHolder.current() == null) {
			return
		}
		router.navigateTo(
			getGroupEditScreen(
				chatId = chatId,
				title = title,
				description = description,
			),
		)
	}

	override fun navigateToPerson(userId: String, corporate: Boolean) {
		router.navigateTo(
			getPersonScreen(
				userId = userId,
				corporate = corporate,
			),
		)
	}

	override fun navigateToMessage(chatId: String, title: String, corporate: Boolean, messageId: String, rootId: String?) {
		if (ChatSessionHolder.current() == null) {
			return
		}

		router.navigateTo(
			getConversationScreen(
				chatId = chatId,
				title = title,
				corporate = corporate,
				messageId = rootId,
				focusedMessageId = messageId,
			),
		)
	}

	override fun navigateToCall(chatId: String, title: String, video: Boolean) {
		if (ChatSessionHolder.current() == null) {
			return
		}
		router.navigateTo(
			getCallScreen(
				chatId = chatId,
				title = title,
				personId = "",
				incoming = false,
				callId = "",
				video = video,
			),
		)
	}

	override fun navigateToPlan(chatId: String, title: String, corporate: Boolean) {
		router.navigateTo(
			getPlanScreen(
				chatId = chatId,
				title = title,
				corporate = corporate,
			),
		)
	}

	override fun navigateToConversation(chatId: String, title: String, corporate: Boolean) {
		if (ChatSessionHolder.current() == null) {
			return
		}
		router.navigateTo(
			getConversationScreen(
				chatId = chatId,
				title = title,
				corporate = corporate,
			),
		)
	}
}
