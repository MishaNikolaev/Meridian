package com.nmichail.meridian.features.calls.catalog.data.mapper

import com.nmichail.meridian.features.calls.catalog.data.model.CallHistoryItemDto
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.calls.data.mapper.toCallPhase
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase

internal fun CallHistoryItemDto.toRecord(chat: Chat?, userId: String): CallRecord {
	val outgoing = initiatorUserId == userId
	val callPhase = state.toCallPhase()
	val phase = when {
		outgoing                                                   -> callPhase
		participation == "MISSED"                                  -> CallPhase.MISSED
		participation == "DECLINED"                                -> CallPhase.DECLINED
		participation == "INVITED" && callPhase == CallPhase.ENDED -> CallPhase.MISSED
		else                                                       -> callPhase
	}

	return CallRecord(
		chatId = chatId,
		title = chat?.title.orEmpty(),
		personId = chat?.personId.orEmpty(),
		photoId = chat?.photoId.orEmpty(),
		outgoing = outgoing,
		chatType = chat?.type,
		phase = phase,
		startedAt = startedAt,
		endedAt = endedAt,
	)
}