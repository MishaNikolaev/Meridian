package com.nmichail.meridian.features.calls.conference.presentation

sealed interface ConferenceIntent {
	data class OpenMeeting(
		val title: String,
		val code: String,
		val photoId: String = "",
	) : ConferenceIntent

	data class JoinMeeting(
		val code: String,
	) : ConferenceIntent

	data object Restore : ConferenceIntent

	data class Connect(
		val microphone: Boolean,
		val camera: Boolean,
	) : ConferenceIntent

	data object ToggleMicrophone : ConferenceIntent

	data object ToggleCamera : ConferenceIntent

	data object ToggleSpeaker : ConferenceIntent

	data object ToggleRecord : ConferenceIntent

	data object Minimize : ConferenceIntent

	data object End : ConferenceIntent
}