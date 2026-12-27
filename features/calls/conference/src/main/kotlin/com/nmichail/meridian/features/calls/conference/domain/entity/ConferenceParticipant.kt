package com.nmichail.meridian.features.calls.conference.domain.entity

data class ConferenceParticipant(
	val userId: String,
	val video: ConferenceVideo?,
	val speaking: Boolean,
)