package com.nmichail.meridian.shared.push.domain.entity

data class PushSettings(
	val id: Int,
	val description: String,
	val enabled: Boolean,
	val notifyBeforeMinutes: Int?,
)