package com.nmichail.meridian.features.notifications.presentation

import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent

data class NotificationItem(
	val event: NotificationEvent,
	val timeLabel: String,
)