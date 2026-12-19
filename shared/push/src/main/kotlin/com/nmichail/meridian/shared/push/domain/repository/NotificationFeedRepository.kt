package com.nmichail.meridian.shared.push.domain.repository

import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import kotlinx.coroutines.flow.Flow

interface NotificationFeedRepository {

	fun observe(): Flow<List<NotificationEvent>>

	fun observeUnreadCount(): Flow<Int>

	suspend fun append(event: NotificationEvent)

	suspend fun markRead(id: String)

	suspend fun markAllRead()
}