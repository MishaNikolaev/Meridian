package com.nmichail.meridian.shared.push.data.repository

import android.content.Context
import androidx.core.content.edit
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.shared.push.data.mapper.toDto
import com.nmichail.meridian.shared.push.data.mapper.toEntity
import com.nmichail.meridian.shared.push.data.model.NotificationFeedDto
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.repository.NotificationFeedRepository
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
class NotificationFeedRepositoryImpl @Inject constructor(
	@ApplicationContext context: Context,
) : NotificationFeedRepository {

	private companion object {
		const val PREFS = "meridian_notifications"
		const val KEY = "feed"
		const val LIMIT = 100
	}

	private val preferences = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
	private val json = Json { ignoreUnknownKeys = true }
	private val mutex = Mutex()
	private val feed = MutableStateFlow(load())

	override fun observe(): Flow<List<NotificationEvent>> = feed

	override fun observeUnreadCount(): Flow<Int> =
		feed.map { items -> items.count { item -> !item.read } }

	override suspend fun append(event: NotificationEvent) {
		mutex.withLock {
			val current = feed.value.toMutableList()
			val index = current.indexOfFirst { item -> matches(item, event) }
			if (index >= 0) {
				val previous = current[index]
				current[index] = event.copy(
					id = previous.id,
					createdAt = event.createdAt,
					read = false,
				)
			} else {
				current.add(0, event)
			}

			val trimmed = current
				.sortedByDescending { item -> item.createdAt }
				.take(LIMIT)
			persist(trimmed)
		}
	}

	override suspend fun markRead(id: String) {
		mutex.withLock {
			val current = feed.value
			if (current.none { item -> item.id == id && !item.read }) {
				return
			}
			persist(
				current.map { item ->
					if (item.id == id) item.copy(read = true) else item
				},
			)
		}
	}

	override suspend fun markAllRead() {
		mutex.withLock {
			val current = feed.value
			if (current.none { item -> !item.read }) {
				return
			}
			persist(current.map { item -> item.copy(read = true) })
		}
	}

	private fun matches(existing: NotificationEvent, incoming: NotificationEvent): Boolean {
		if (incoming.messageId.isNotBlank() && existing.messageId == incoming.messageId) {
			return true
		}
		if (incoming.callId.isNotBlank() && existing.callId == incoming.callId) {
			return true
		}
		return false
	}

	private fun load(): List<NotificationEvent> {
		val raw = preferences.getString(KEY, null) ?: return emptyList()
		return try {
			json.decodeFromString<NotificationFeedDto>(raw).items.mapNotNull { item -> item.toEntity() }
		} catch (_: SerializationException) {
			emptyList()
		}
	}

	private fun persist(items: List<NotificationEvent>) {
		val raw = json.encodeToString(NotificationFeedDto(items = items.map { item -> item.toDto() }))
		preferences.edit { putString(KEY, raw) }
		feed.value = items
	}
}