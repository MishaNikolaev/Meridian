package com.nmichail.meridian.shared.bots.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class BotCardDto(
	val id: String,
	val title: String,
	val subtitle: String,
	val description: String,
	val started: Boolean,
	val repository: String,
	val commands: List<BotCommandDto>,
	val preview: String,
	val sentAt: String,
	val unread: Int,
)