package com.nmichail.meridian.features.bots.presentation

sealed interface BotCardIntent {

	data object Load : BotCardIntent

	data object Back : BotCardIntent

	data object Start : BotCardIntent

	data class Command(val command: String) : BotCardIntent
}