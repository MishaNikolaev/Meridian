package com.nmichail.meridian.shared.bots.domain.entity

data class BotCard(
	val title: String,
	val subtitle: String,
	val description: String,
	val started: Boolean,
	val repository: String,
	val commands: List<BotCommand>,
	val preview: String,
	val sentAt: String,
	val unread: Int,
)