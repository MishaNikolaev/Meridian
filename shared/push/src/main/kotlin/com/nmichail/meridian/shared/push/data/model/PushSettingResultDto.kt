package com.nmichail.meridian.shared.push.data.model

import kotlinx.serialization.Serializable

@Serializable
data class PushSettingResultDto(
	val id: Int,
	val description: String,
	val isEnabled: Boolean,
	val notifyBeforeMinutes: Int?,
)