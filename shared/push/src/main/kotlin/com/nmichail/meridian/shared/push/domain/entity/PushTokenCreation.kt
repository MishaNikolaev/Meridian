package com.nmichail.meridian.shared.push.domain.entity

data class PushTokenCreation(
	val deviceId: String,
	val token: String,
)