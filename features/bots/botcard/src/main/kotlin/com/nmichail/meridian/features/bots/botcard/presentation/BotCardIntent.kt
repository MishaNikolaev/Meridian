package com.nmichail.meridian.features.bots.botcard.presentation

sealed interface BotCardIntent {

	data class Load(val botId: String) : BotCardIntent

	data object Back : BotCardIntent

	data object Start : BotCardIntent

	data class Command(val command: String) : BotCardIntent
}