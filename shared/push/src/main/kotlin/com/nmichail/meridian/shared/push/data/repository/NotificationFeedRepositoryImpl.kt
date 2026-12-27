package com.nmichail.meridian.shared.push.data.repository

import com.nmichail.meridian.shared.push.data.datasource.NotificationFeedDataSource
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.repository.NotificationFeedRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class NotificationFeedRepositoryImpl @Inject constructor(
	private val dataSource: NotificationFeedDataSource,
) : NotificationFeedRepository {

	private companion object {
		const val LIMIT = 100
		const val BOT_CHAT = "bot:review"
		const val JIRA_CHAT = "bot:jira"
		const val VACATION_CHAT = "bot:vacation"
		const val CONFERENCE_CHAT = "bot:conference"
		const val RECORDINGS_CHAT = "bot:recordings"
		val BOT_CHATS = setOf(BOT_CHAT, JIRA_CHAT, VACATION_CHAT, CONFERENCE_CHAT, RECORDINGS_CHAT)
	}

	private val mutex = Mutex()
	private val feed = MutableStateFlow(dataSource.loadNotificationFeed())

	override fun observe(): Flow<List<NotificationEvent>> = feed

	override fun observeUnreadCount(): Flow<Int> =
		feed.map { items -> items.count { item -> !item.read } }

	override suspend fun append(event: NotificationEvent) {
		mutex.withLock {
			val incoming = event.withBotPhoto()
			val current = feed.value.toMutableList()
			val index = current.indexOfFirst { item -> matches(item, incoming) }
			if (index >= 0) {
				val previous = current[index]
				current[index] = incoming.copy(
					id = previous.id,
					createdAt = incoming.createdAt,
					read = false,
				)
			} else {
				current.add(0, incoming)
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

	private fun persist(items: List<NotificationEvent>) {
		dataSource.saveNotificationFeed(items)
		feed.value = items
	}

	private fun NotificationEvent.withBotPhoto(): NotificationEvent {
		if (!botChat() || photoId.isNotBlank()) {
			return this
		}
		return copy(photoId = chatId)
	}

	private fun NotificationEvent.botChat(): Boolean = chatId in BOT_CHATS
}
