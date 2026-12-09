package com.nmichail.meridian.features.contacts.presentation

import com.nmichail.meridian.features.contacts.domain.entity.Contact

sealed interface ContactsState {

	data object Initial : ContactsState

	data object Loading : ContactsState

	data class Content(
		val query: String,
		val contacts: List<Contact>,
		val corporate: List<Contact>,
		val external: List<Contact>,
	) : ContactsState

	data class Error(
		val message: Int,
	) : ContactsState
}