package com.nmichail.meridian.shared.calls.data.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class FinishedConferenceDto(
	val title: String,
	val participants: Int,
	val startedAt: Long,
	val endedAt: Long,
	val photoId: String,
	val faces: List<String>,
)