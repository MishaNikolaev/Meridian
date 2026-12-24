package com.nmichail.meridian.features.bots.presentation

sealed interface BotChatIntent {

	data class Load(
		val botId: String,
		val messageId: String,
	) : BotChatIntent

	data object Back : BotChatIntent

	data object OpenCard : BotChatIntent

	data class Draft(val text: String) : BotChatIntent

	data object Send : BotChatIntent

	data class Action(
		val messageId: String,
		val action: String,
		val url: String,
	) : BotChatIntent

	data class OpenLink(val url: String) : BotChatIntent

	data class OpenPerson(val username: String) : BotChatIntent
}