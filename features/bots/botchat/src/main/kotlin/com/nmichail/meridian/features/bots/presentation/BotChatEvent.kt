package com.nmichail.meridian.features.bots.presentation

sealed interface BotChatEvent {

	data object NoConnection : BotChatEvent

	data object Error : BotChatEvent

	data class OpenUrl(val url: String) : BotChatEvent

	data class OpenFile(
		val name: String,
		val type: String,
		val bytes: ByteArray,
	) : BotChatEvent
}