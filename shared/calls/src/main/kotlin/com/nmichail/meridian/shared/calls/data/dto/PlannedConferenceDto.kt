package com.nmichail.meridian.shared.calls.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class PlannedConferenceDto(
	val code: String,
	val title: String,
	val details: String,
	val photoId: String,
	val organizerId: String,
	val guests: List<PlannedGuestDto>,
	val startsAt: Long,
	val endsAt: Long,
	val record: Boolean,
	val opened: Boolean,
)