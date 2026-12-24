package com.nmichail.meridian.shared.bots.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class BotActionRequestDto(
	val messageId: String,
	val action: String,
)