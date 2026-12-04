package com.nmichail.meridian.features.profile.busy.presentation

import java.time.LocalDate

sealed interface BusyIntent {
	data object Load : BusyIntent

	data object Back : BusyIntent

	data class PickDay(val date: LocalDate) : BusyIntent

	data class Toggle(val slot: Int) : BusyIntent
}