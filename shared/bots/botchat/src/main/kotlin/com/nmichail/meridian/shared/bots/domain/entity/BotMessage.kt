package com.nmichail.meridian.shared.bots.domain.entity

data class BotMessage(
	val id: String,
	val mine: Boolean,
	val title: String,
	val text: String,
	val meta: List<String>,
	val sentAt: String,
	val url: String,
	val pullNumber: Int,
	val actions: List<BotAction>,
)