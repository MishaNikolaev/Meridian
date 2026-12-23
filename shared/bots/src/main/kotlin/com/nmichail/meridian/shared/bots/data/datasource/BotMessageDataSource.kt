package com.nmichail.meridian.shared.bots.data.datasource

import android.content.Context
import androidx.core.content.edit
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.shared.bots.data.dto.BotMessageDto
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

interface BotMessageDataSource {

	fun loadBotMessages(botId: String): List<BotMessageDto>

	fun saveBotMessages(botId: String, messages: List<BotMessageDto>)
}

class BotMessageDataSourceImpl @Inject constructor(
	@ApplicationContext context: Context,
) : BotMessageDataSource {

	private companion object {
		const val BOT_MESSAGES_PREFERENCES = "meridian_bot_review"
		const val BOT_MESSAGES_KEY = "messages"
	}

	private val preferences = context.getSharedPreferences(BOT_MESSAGES_PREFERENCES, Context.MODE_PRIVATE)
	private val json = Json { ignoreUnknownKeys = true }

	override fun loadBotMessages(botId: String): List<BotMessageDto> =
		savedMessages()[botId].orEmpty()

	override fun saveBotMessages(botId: String, messages: List<BotMessageDto>) {
		preferences.edit {
			putString(BOT_MESSAGES_KEY, json.encodeToString(savedMessages() + (botId to messages)))
		}
	}

	private fun savedMessages(): Map<String, List<BotMessageDto>> {
		val messagesJson = preferences.getString(BOT_MESSAGES_KEY, null) ?: return emptyMap()
		return try {
			json.decodeFromString<Map<String, List<BotMessageDto>>>(messagesJson)
		} catch (_: SerializationException) {
			emptyMap()
		}
	}
}