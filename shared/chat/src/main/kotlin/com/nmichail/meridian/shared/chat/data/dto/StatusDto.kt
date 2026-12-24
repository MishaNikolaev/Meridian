package com.nmichail.meridian.shared.chat.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class StatusDto(
	val online: Boolean,
	val lastSeenAt: String?,
)