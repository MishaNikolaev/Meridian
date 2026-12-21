package com.nmichail.meridian.shared.bots.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class BotCommandDto(
	val command: String,
	val hint: String,
)