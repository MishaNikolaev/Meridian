package com.nmichail.meridian.shared.push.domain.entity

data class NotificationEvent(
	val id: String,
	val kind: NotificationKind,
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