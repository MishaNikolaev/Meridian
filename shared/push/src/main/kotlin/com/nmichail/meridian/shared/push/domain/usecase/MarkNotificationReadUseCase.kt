package com.nmichail.meridian.shared.push.domain.usecase

import com.nmichail.meridian.shared.push.domain.repository.NotificationFeedRepository
import javax.inject.Inject

class MarkNotificationReadUseCase @Inject constructor(
	private val repository: NotificationFeedRepository,
) {

	suspend operator fun invoke(id: String) {
		repository.markRead(id)
	}
}