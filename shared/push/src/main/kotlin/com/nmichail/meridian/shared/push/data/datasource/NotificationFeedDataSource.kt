package com.nmichail.meridian.shared.push.data.datasource

import android.content.Context
import androidx.core.content.edit
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.shared.push.data.mapper.toDto
import com.nmichail.meridian.shared.push.data.mapper.toEntity
import com.nmichail.meridian.shared.push.data.model.NotificationFeedDto
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

interface NotificationFeedDataSource {

	fun loadNotificationFeed(): List<NotificationEvent>

	fun saveNotificationFeed(items: List<NotificationEvent>)
}

class NotificationFeedDataSourceImpl @Inject constructor(
	@ApplicationContext context: Context,
) : NotificationFeedDataSource {

	private companion object {
		const val PREFS = "meridian_notifications"
		const val KEY = "feed"
		const val BOT_CHAT = "bot:review"
		const val JIRA_CHAT = "bot:jira"
		const val VACATION_CHAT = "bot:vacation"
		const val CONFERENCE_CHAT = "bot:conference"
		const val RECORDINGS_CHAT = "bot:recordings"
		val BOT_CHATS = setOf(BOT_CHAT, JIRA_CHAT, VACATION_CHAT, CONFERENCE_CHAT, RECORDINGS_CHAT)
	}

	private val preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
	private val json = Json { ignoreUnknownKeys = true }

	override fun loadNotificationFeed(): List<NotificationEvent> {
		val feedJson = preferences.getString(KEY, null) ?: return emptyList()

		return try {
			json.decodeFromString<NotificationFeedDto>(feedJson).items.mapNotNull { item ->
				item.toEntity()?.withBotPhoto()
			}
		} catch (_: SerializationException) {
			emptyList()
		}
	}

	override fun saveNotificationFeed(items: List<NotificationEvent>) {
		val feedJson = json.encodeToString(NotificationFeedDto(items = items.map { item -> item.toDto() }))
		preferences.edit(commit = true) {
			putString(KEY, feedJson)
		}
	}

	private fun NotificationEvent.withBotPhoto(): NotificationEvent {
		if (!botChat() || photoId.isNotBlank()) {
			return this
		}
		return copy(photoId = chatId)
	}

	private fun NotificationEvent.botChat(): Boolean = chatId in BOT_CHATS
}