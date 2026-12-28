package com.nmichail.meridian.features.bots.botcard.presentation

import com.nmichail.meridian.shared.bots.domain.entity.BotCommand

sealed interface BotCardState {

	data object Initial : BotCardState

	data object Loading : BotCardState

	data class Content(
		val title: String,
		val subtitle: String,
		val description: String,
		val started: Boolean,
		val repository: String,
		val commands: List<BotCommand>,
		val starting: Boolean,
		val botId: String,
	) : BotCardState

	data class Error(
		val message: Int,
	) : BotCardState
}