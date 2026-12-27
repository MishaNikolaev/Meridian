package com.nmichail.meridian.features.calls.conference.data.model

import kotlinx.serialization.Serializable

@Serializable
data class RecordingStatusDto(
	val recording: Boolean,
	val id: String,
)