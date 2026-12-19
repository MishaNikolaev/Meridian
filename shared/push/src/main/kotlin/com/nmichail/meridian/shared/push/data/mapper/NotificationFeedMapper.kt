package com.nmichail.meridian.shared.push.data.mapper

import com.nmichail.meridian.shared.push.data.model.NotificationEventDto
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.entity.NotificationKind

internal fun NotificationEventDto.toEntity(): NotificationEvent? {
	val notification = try {
		NotificationKind.valueOf(kind)
	} catch (_: IllegalArgumentException) {
		return null
	}

	return NotificationEvent(
		id = id,
		kind = notification,
		title = title,
		body = body,
		chatId = chatId,
		messageId = messageId,
		threadRoot = threadRoot,
		callId = callId,
		personId = personId,
		chatTitle = chatTitle,
		corporate = corporate,
		video = video,
		photoId = photoId,
		createdAt = createdAt,
		read = read,
	)
}

internal fun NotificationEvent.toDto(): NotificationEventDto =
	NotificationEventDto(
		id = id,
		kind = kind.name,
		title = title,
		body = body,
		chatId = chatId,
		messageId = messageId,
		threadRoot = threadRoot,
		callId = callId,
		personId = personId,
		chatTitle = chatTitle,
		corporate = corporate,
		video = video,
		photoId = photoId,
		createdAt = createdAt,
		read = read,
	)