package com.nmichail.meridian.features.calls.signal.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class RecipientDeviceDto(
	val deviceId: String,
	val body: String,
)