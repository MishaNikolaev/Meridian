package com.nmichail.meridian.features.calls.conference.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ConferenceAccessDto(
	val url: String,
	val token: String,
)