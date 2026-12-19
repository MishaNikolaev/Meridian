package com.nmichail.meridian.shared.push.data.model

import kotlinx.serialization.Serializable

@Serializable
data class PushSettingDto(
	val id: Int,
	val isEnabled: Boolean,
	val notifyBeforeMinutes: Int?,
)