package com.nmichail.meridian.shared.signal.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class SignalMessageDto(
	val senderDeviceId: String,
	val body: String,
)