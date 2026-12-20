package com.nmichail.meridian.shared.bots.data.datasource

import android.content.Context
import androidx.core.content.edit
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.shared.bots.data.dto.BotMessageDto
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

interface BotMessageDataSource {

	fun loadBotMessages(): List<BotMessageDto>

	fun saveBotMessages(messages: List<BotMessageDto>)
}

class BotMessageDataSourceImpl @Inject constructor(
	@ApplicationContext context: Context,
) : BotMessageDataSource {

	private companion object {
		const val STORE = "meridian_bot_review"
		const val KEY = "messages"
	}

	private val preferences = context.getSharedPreferences(STORE, Context.MODE_PRIVATE)
	private val json = Json { ignoreUnknownKeys = true }

	override fun loadBotMessages(): List<BotMessageDto> {
		val raw = preferences.getString(KEY, null) ?: return emptyList()
		return try {
			json.decodeFromString<List<BotMessageDto>>(raw)
		} catch (_: SerializationException) {
			emptyList()
		}
	}

	override fun saveBotMessages(messages: List<BotMessageDto>) {
		preferences.edit {
			putString(KEY, json.encodeToString(messages))
		}
	}
}