package com.nmichail.meridian.features.contacts.unregistered.presentation

sealed interface UnregisteredAccountIntent {

	data object Back : UnregisteredAccountIntent
}