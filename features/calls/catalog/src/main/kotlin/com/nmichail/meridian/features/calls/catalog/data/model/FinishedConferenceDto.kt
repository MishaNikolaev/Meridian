package com.nmichail.meridian.features.calls.catalog.data.model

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