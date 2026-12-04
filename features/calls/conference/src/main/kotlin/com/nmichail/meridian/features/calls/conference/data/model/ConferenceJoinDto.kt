package com.nmichail.meridian.features.calls.conference.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ConferenceJoinDto(
	val title: String,
	val photo: String,
)