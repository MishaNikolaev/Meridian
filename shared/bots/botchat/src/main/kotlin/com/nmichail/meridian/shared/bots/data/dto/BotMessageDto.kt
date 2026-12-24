package com.nmichail.meridian.shared.bots.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class BotMessageDto(
	val id: String,
	val mine: Boolean,
	val title: String,
	val text: String,
	val meta: List<String>,
	val sentAt: String,
	val url: String,
	val pullNumber: Int,
	val actions: List<BotActionDto>,
)