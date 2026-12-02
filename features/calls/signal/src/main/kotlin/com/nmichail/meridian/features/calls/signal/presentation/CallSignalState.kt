package com.nmichail.meridian.features.calls.signal.presentation

import com.nmichail.meridian.shared.calls.domain.entity.CallPhase

sealed interface CallSignalState {

	data object Initial : CallSignalState

	data object Loading : CallSignalState

	data class Content(
		val callId: String,
		val chatId: String,
		val phase: CallPhase?,
		val signals: List<String>,
	) : CallSignalState

	data class Error(
		val message: Int,
	) : CallSignalState
}