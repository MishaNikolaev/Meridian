package com.nmichail.meridian.features.calls.catalog.data.model

import kotlinx.serialization.Serializable

@Serializable
data class CallIceDto(
	val stunUrl: String,
	val turnUrl: String,
	val turnUsername: String,
	val turnPassword: String,
)