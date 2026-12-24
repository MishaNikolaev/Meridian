package com.nmichail.meridian.shared.bots.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class BotMessagesDto(
	val messages: List<BotMessageDto>,
)