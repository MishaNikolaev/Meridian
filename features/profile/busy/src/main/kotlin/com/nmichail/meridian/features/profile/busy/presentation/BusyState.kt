package com.nmichail.meridian.features.profile.busy.presentation

import java.time.LocalDate

sealed interface BusyState {
	data object Initial : BusyState

	data class Loading(
		val day: LocalDate,
	) : BusyState

	data class Content(
		val day: LocalDate,
		val slots: Set<Int>,
		val updating: Boolean,
	) : BusyState

	data class Error(
		val day: LocalDate,
		val message: Int,
	) : BusyState
}