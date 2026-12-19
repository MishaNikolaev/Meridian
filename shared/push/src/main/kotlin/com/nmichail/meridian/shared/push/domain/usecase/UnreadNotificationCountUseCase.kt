package com.nmichail.meridian.shared.push.domain.usecase

import com.nmichail.meridian.shared.push.domain.repository.NotificationFeedRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class UnreadNotificationCountUseCase @Inject constructor(
	private val repository: NotificationFeedRepository,
) {

	operator fun invoke(): Flow<Int> = repository.observeUnreadCount()
}