package com.nmichail.meridian.shared.push.data.model

import kotlinx.serialization.Serializable

@Serializable
data class PushSettingsRequest(
	val notificationSettings: List<PushSettingDto>,
)