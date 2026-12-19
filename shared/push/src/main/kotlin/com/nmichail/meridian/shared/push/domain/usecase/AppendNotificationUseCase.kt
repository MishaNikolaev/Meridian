package com.nmichail.meridian.shared.push.domain.usecase

import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.repository.NotificationFeedRepository
import javax.inject.Inject

class AppendNotificationUseCase @Inject constructor(
	private val repository: NotificationFeedRepository,
) {

	suspend operator fun invoke(event: NotificationEvent) {
		repository.append(event)
	}
}