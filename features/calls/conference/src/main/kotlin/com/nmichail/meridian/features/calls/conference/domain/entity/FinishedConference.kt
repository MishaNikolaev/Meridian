package com.nmichail.meridian.features.calls.conference.domain.entity

data class FinishedConference(
	val title: String,
	val participants: Int,
	val startedAt: Long,
	val endedAt: Long,
	val photoId: String = "",
	val faces: List<String> = emptyList(),
)