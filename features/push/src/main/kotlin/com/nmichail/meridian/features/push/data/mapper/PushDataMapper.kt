package com.nmichail.meridian.features.push.data.mapper

import com.nmichail.meridian.features.push.domain.entity.PushDataEntity
import com.nmichail.meridian.features.push.domain.entity.PushType

private const val TITLE = "title"
private const val BODY = "body"
private const val MOBILE_PUSH_TYPE = "mobile_push_type"
private const val CHAT_ID = "chat_id"
private const val MESSAGE_ID = "message_id"
private const val THREAD_ROOT = "thread_root"
private const val CALL_ID = "call_id"
private const val VIDEO = "video"
private const val CORPORATE = "corporate"
private const val PERSON_ID = "person_id"
private const val CHAT_TITLE = "chat_title"
private const val PHOTO_ID = "photo_id"
private const val STATE = "state"

internal fun Map<String, String>.toEntity(): PushDataEntity =
	PushDataEntity(
		title = this[TITLE].orEmpty(),
		body = this[BODY].orEmpty(),
		pushType = when (this[MOBILE_PUSH_TYPE]) {
			"CALL"  -> PushType.CALL
			"GROUP" -> PushType.GROUP
			else    -> PushType.CHAT
		},
		chatId = this[CHAT_ID].orEmpty(),
		messageId = this[MESSAGE_ID].orEmpty(),
		threadRoot = this[THREAD_ROOT].orEmpty(),
		callId = this[CALL_ID].orEmpty(),
		video = this[VIDEO].equals("true", ignoreCase = true),
		corporate = this[CORPORATE].equals("true", ignoreCase = true),
		personId = this[PERSON_ID].orEmpty(),
		chatTitle = this[CHAT_TITLE].orEmpty(),
		photoId = this[PHOTO_ID].orEmpty(),
		state = this[STATE].orEmpty(),
	)
