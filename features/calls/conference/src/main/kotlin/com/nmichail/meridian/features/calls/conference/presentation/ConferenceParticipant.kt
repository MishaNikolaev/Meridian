package com.nmichail.meridian.features.calls.conference.presentation

data class ConferenceParticipant(
	val userId: String,
	val video: ConferenceVideo?,
	val speaking: Boolean,
)