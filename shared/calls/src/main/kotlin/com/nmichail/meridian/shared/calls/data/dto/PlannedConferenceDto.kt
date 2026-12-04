package com.nmichail.meridian.shared.calls.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class PlannedConferenceDto(
	val code: String,
	val title: String,
	val details: String,
	val photoId: String,
)