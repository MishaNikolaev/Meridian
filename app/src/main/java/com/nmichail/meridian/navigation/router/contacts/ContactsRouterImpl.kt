package com.nmichail.meridian.navigation.router.contacts

import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.di.ChatSessionHolder
import com.nmichail.meridian.features.contacts.presentation.ContactsRouter
import com.nmichail.meridian.features.contacts.unregistered.presentation.UnregisteredAccountRouter
import com.nmichail.meridian.features.contacts.unregistered.presentation.getUnregisteredAccountScreen
import com.nmichail.meridian.features.conversation.presentation.getConversationScreen
import com.nmichail.meridian.features.person.presentation.getPersonScreen
import javax.inject.Inject

class ContactsRouterImpl @Inject constructor(
	private val router: GlobalRouter,
) : ContactsRouter, UnregisteredAccountRouter {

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

	override fun navigateToPerson(userId: String, corporate: Boolean) {
		router.navigateTo(
			getPersonScreen(
				userId = userId,
				corporate = corporate,
			),
		)
	}

	override fun navigateToAccount(id: String, name: String, phone: String, photo: String) {
		router.navigateTo(
			getUnregisteredAccountScreen(
				id = id,
				name = name,
				phone = phone,
				photo = photo,
			),
		)
	}

	override fun navigateBack() {
		router.navigateBack()
	}
}