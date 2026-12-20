package com.nmichail.meridian.features.bots.presentation

sealed interface BotChatEvent {

	data class OpenUrl(val url: String) : BotChatEvent
}