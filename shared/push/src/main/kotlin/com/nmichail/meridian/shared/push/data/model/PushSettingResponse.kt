package com.nmichail.meridian.shared.push.data.model

import kotlinx.serialization.Serializable

@Serializable
data class PushSettingResponse(
	val notificationSettings: List<PushSettingResultDto>,
)