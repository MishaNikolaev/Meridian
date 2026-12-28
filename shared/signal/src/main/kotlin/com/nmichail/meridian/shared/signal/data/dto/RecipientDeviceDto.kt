package com.nmichail.meridian.shared.signal.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class RecipientDeviceDto(
	val deviceId: String,
	val body: String,
)