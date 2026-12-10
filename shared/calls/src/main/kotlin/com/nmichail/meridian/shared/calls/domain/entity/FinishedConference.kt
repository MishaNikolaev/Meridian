package com.nmichail.meridian.shared.calls.domain.entity

data class FinishedConference(
	val code: String,
	val title: String,
	val participants: Int,
	val startedAt: Long,
	val endedAt: Long,
	val photoId: String,
	val faces: List<String>,
)