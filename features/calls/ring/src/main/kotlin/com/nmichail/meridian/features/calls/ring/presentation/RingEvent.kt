package com.nmichail.meridian.features.calls.ring.presentation

sealed interface RingEvent {

	data class Accepted(val callId: String) : RingEvent

	data class Closed(val callId: String) : RingEvent
}