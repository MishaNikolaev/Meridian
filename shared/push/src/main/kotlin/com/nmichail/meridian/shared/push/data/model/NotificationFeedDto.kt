package com.nmichail.meridian.shared.push.data.model

import kotlinx.serialization.Serializable

@Serializable
data class NotificationFeedDto(
	val items: List<NotificationEventDto>,
)