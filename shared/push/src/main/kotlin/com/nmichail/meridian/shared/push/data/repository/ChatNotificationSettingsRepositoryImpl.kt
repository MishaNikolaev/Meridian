package com.nmichail.meridian.shared.push.data.repository

import android.content.Context
import androidx.core.content.edit
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.shared.push.domain.repository.ChatNotificationSettingsRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

@Singleton
class ChatNotificationSettingsRepositoryImpl @Inject constructor(
	@ApplicationContext context: Context,
) : ChatNotificationSettingsRepository {

	private companion object {
		const val PREFS = "meridian_chat_notifications"
		const val KEY = "muted"
	}

	private val preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
	private val json = Json { ignoreUnknownKeys = true }
	private val mutex = Mutex()
	private val mutedId = MutableStateFlow(readMutedId())

	override fun readEnabled(chatId: String): Boolean =
		chatId.isNotBlank() && chatId !in mutedId.value

	override fun observeEnabled(chatId: String): Flow<Boolean> =
		mutedId.map { id -> chatId.isNotBlank() && chatId !in id }

	override suspend fun saveEnabled(chatId: String, enabled: Boolean) {
		if (chatId.isBlank()) {
			return
		}
		mutex.withLock {
			val next = mutedId.value.toMutableSet()

			if (enabled) {
				next.remove(chatId)
			} else {
				next.add(chatId)
			}

			saveMutedId(next)
		}
	}

	private fun readMutedId(): Set<String> {
		val mutedJson = preferences.getString(KEY, null) ?: return emptySet()

		return try {
			json.decodeFromString<List<String>>(mutedJson).toSet()
		} catch (_: SerializationException) {
			emptySet()
		}
	}

	private fun saveMutedId(id: Set<String>) {
		preferences.edit {
			putString(KEY, json.encodeToString(id.toList()))
		}
		mutedId.value = id
	}
}