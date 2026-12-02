package com.nmichail.meridian.shared.chat.domain.entity

import com.nmichail.meridian.shared.calls.domain.entity.CallMedia
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase

data class RingNotice(
	val callId: String,
	val chatId: String,
	val phase: CallPhase,
	val actorUserId: String,
	val media: CallMedia,
)
