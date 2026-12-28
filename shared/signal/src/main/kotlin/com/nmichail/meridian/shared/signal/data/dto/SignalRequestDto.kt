package com.nmichail.meridian.shared.signal.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class SignalRequestDto(
	val devices: List<RecipientDeviceDto>,
)