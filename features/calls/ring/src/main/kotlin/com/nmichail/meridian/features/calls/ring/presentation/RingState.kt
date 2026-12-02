package com.nmichail.meridian.features.calls.ring.presentation

sealed interface RingState {

	data object Initial : RingState

	data class Loading(
		val callId: String,
		val chatId: String,
		val video: Boolean,
	) : RingState

	data class Content(
		val callId: String,
		val chatId: String,
		val title: String,
		val personId: String,
		val video: Boolean,
	) : RingState

	data class Error(val message: Int) : RingState
}