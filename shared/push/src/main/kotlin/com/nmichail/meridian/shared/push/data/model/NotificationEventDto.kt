package com.nmichail.meridian.shared.push.data.model

import kotlinx.serialization.Serializable

@Serializable
data class NotificationEventDto(
	val id: String,
	val kind: String,
	val title: String,
	val body: String,
	val chatId: String,
	val messageId: String,
	val threadRoot: String,
	val callId: String,
	val personId: String,
	val chatTitle: String,
	val corporate: Boolean,
	val video: Boolean,
	val photoId: String,
	val createdAt: Long,
	val read: Boolean,
)