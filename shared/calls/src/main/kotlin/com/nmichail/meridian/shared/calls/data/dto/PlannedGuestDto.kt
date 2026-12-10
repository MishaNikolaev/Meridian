package com.nmichail.meridian.shared.calls.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class PlannedGuestDto(
	val userId: String,
	val name: String,
)