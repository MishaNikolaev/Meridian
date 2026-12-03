package com.nmichail.meridian.shared.chat.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class DeviceMessageDto(
	val deviceId: String,
	val body: String,
)
