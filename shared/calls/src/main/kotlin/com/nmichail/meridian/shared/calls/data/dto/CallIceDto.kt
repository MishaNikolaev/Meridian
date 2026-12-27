package com.nmichail.meridian.shared.calls.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class CallIceDto(
	val stunUrl: String,
	val turnUrl: String,
	val turnUsername: String,
	val turnPassword: String,
)
