package com.nmichail.meridian.features.notifications.presentation

import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent

sealed interface NotificationsIntent {

	data object Load : NotificationsIntent

	data object NavigateBack : NotificationsIntent

	data class Open(
		val event: NotificationEvent,
	) : NotificationsIntent
}