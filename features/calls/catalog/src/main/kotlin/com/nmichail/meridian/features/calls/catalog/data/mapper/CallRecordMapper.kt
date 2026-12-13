package com.nmichail.meridian.features.calls.catalog.data.mapper

import com.nmichail.meridian.features.calls.catalog.data.model.CallHistoryItemDto
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.calls.data.mapper.toCallPhase

internal fun CallHistoryItemDto.toRecord(chat: Chat, userId: String): CallRecord = CallRecord(
	chatId = chatId,
	title = chat.title,
	personId = chat.personId.orEmpty(),
	photoId = chat.photoId,
	outgoing = initiatorUserId == userId,
	chatType = chat.type,
	phase = state.toCallPhase(),
	startedAt = startedAt,
	endedAt = endedAt,
)
