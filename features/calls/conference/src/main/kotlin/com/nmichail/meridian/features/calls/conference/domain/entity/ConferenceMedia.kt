package com.nmichail.meridian.features.calls.conference.domain.entity

data class ConferenceMedia(
	val connectedAt: Long,
	val localVideo: ConferenceVideo?,
	val microphone: Boolean,
	val camera: Boolean,
	val speaking: Boolean,
	val participants: List<ConferenceParticipant>,
	val title: String,
	val photo: String,
)