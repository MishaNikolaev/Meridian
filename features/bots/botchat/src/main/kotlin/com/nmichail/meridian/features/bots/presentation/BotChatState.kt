package com.nmichail.meridian.features.bots.presentation

import com.nmichail.meridian.shared.bots.domain.entity.BotMessage

sealed interface BotChatState {

	data object Initial : BotChatState

	data object Loading : BotChatState

	data class Content(
		val messages: List<BotMessage>,
		val draft: String,
		val sending: Boolean,
		val messageId: String,
		val botId: String,
		val selfId: String,
	) : BotChatState

	data class Error(
		val message: Int,
	) : BotChatState
}