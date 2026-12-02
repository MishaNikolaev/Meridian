package com.nmichail.meridian.features.calls.ring.presentation

import com.nmichail.meridian.shared.calls.domain.entity.CallMedia
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase

sealed interface RingIntent {

	data class Update(
		val callId: String,
		val chatId: String,
		val phase: CallPhase,
		val actorUserId: String,
		val media: CallMedia,
	) : RingIntent

	data class Answer(
		val callId: String,
		val chatId: String,
		val title: String,
		val personId: String,
		val video: Boolean,
	) : RingIntent

	data class Decline(val callId: String) : RingIntent

	data class Open(
		val callId: String,
		val chatId: String,
		val title: String,
		val personId: String,
		val video: Boolean,
		val accepted: Boolean,
	) : RingIntent
}