package com.nmichail.meridian.shared.calls.domain.entity

data class PlannedConference(
	val code: String,
	val title: String,
	val details: String,
	val photoId: String,
	val organizerId: String,
	val guests: List<PlannedGuest>,
	val startsAt: Long,
	val endsAt: Long,
	val record: Boolean,
	val opened: Boolean,
)