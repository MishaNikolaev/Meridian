package com.nmichail.meridian.features.contacts.presentation

import com.nmichail.meridian.features.contacts.domain.entity.Contact

sealed interface ContactsIntent {

	data object Load : ContactsIntent

	data class LoadPhoto(val userId: String) : ContactsIntent

	data class ChangeQuery(
		val query: String,
	) : ContactsIntent

	data class OpenChat(
		val contact: Contact,
	) : ContactsIntent

	data class OpenPerson(
		val contact: Contact,
	) : ContactsIntent
}