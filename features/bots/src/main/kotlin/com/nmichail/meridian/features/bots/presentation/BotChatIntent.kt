package com.nmichail.meridian.features.bots.presentation

sealed interface BotChatIntent {

	data object Load : BotChatIntent

	data object Back : BotChatIntent

	data object OpenCard : BotChatIntent

	data class Draft(val text: String) : BotChatIntent

	data object Send : BotChatIntent

	data class Action(
		val messageId: String,
		val action: String,
		val url: String,
	) : BotChatIntent
}