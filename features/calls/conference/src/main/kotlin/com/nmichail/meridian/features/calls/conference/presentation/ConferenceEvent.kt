package com.nmichail.meridian.features.calls.conference.presentation

sealed interface ConferenceEvent {

	data object Permissions : ConferenceEvent

	data object Finished : ConferenceEvent
}