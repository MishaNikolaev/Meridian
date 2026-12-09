package com.nmichail.meridian.features.contacts.presentation

sealed interface ContactsEvent {

	data object CannotWriteSelf : ContactsEvent

	data class CannotOpenChat(
		val message: Int,
	) : ContactsEvent
}
