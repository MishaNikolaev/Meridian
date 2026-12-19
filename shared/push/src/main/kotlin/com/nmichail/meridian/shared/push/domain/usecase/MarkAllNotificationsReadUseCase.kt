package com.nmichail.meridian.shared.push.domain.usecase

import com.nmichail.meridian.shared.push.domain.repository.NotificationFeedRepository
import javax.inject.Inject

class MarkAllNotificationsReadUseCase @Inject constructor(
	private val repository: NotificationFeedRepository,
) {

	suspend operator fun invoke() {
		repository.markAllRead()
	}
}