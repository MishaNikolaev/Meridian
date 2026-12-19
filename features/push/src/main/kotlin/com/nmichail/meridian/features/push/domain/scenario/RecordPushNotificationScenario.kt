package com.nmichail.meridian.features.push.domain.scenario

import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.usecase.AppendNotificationUseCase
import javax.inject.Inject

class RecordPushNotificationScenario @Inject constructor(
	private val appendNotificationUseCase: AppendNotificationUseCase,
) {

	suspend operator fun invoke(event: NotificationEvent) {
		appendNotificationUseCase(event)
	}
}