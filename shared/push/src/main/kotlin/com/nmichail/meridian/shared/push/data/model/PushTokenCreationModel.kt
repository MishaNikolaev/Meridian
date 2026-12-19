package com.nmichail.meridian.shared.push.data.model

import kotlinx.serialization.Serializable

@Serializable
data class PushTokenCreationModel(
	val deviceId: String,
	val token: String,
	val pushProviderName: String,
)