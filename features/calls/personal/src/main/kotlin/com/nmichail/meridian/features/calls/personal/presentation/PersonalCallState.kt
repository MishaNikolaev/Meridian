package com.nmichail.meridian.features.calls.personal.presentation

import com.nmichail.meridian.features.calls.personal.presentation.compose.call.media.CallConnection
import com.nmichail.meridian.shared.calls.domain.entity.RingStage

sealed interface PersonalCallState {

	data object Initial : PersonalCallState

	data class Loading(
		val chatId: String,
		val incoming: Boolean,
		val video: Boolean,
		val accepted: Boolean,
	) : PersonalCallState

	data class Content(
		val callId: String,
		val stage: RingStage,
		val connectedAt: Long?,
		val remoteVideo: Boolean,
		val muted: Boolean,
		val camera: Boolean,
		val chatId: String,
		val incoming: Boolean,
		val video: Boolean,
		val invited: Boolean,
		val connection: CallConnection?,
		val photoId: String,
	) : PersonalCallState

	data class Error(val message: Int) : PersonalCallState
}