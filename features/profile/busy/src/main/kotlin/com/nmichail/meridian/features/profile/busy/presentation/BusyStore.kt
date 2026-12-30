package com.nmichail.meridian.features.profile.busy.presentation

import com.arkivanov.mvikotlin.core.store.Store
import java.time.LocalDate

interface BusyStore : Store<BusyStore.Intent, BusyStore.State, BusyStore.Label> {

	sealed interface Intent {
		data object Load : Intent

		data object Back : Intent

		data class PickDay(val date: LocalDate) : Intent

		data class Toggle(val slot: Int) : Intent
	}

	sealed interface State {
		data object Initial : State

		data class Loading(
			val day: LocalDate,
		) : State

		data class Content(
			val day: LocalDate,
			val slots: Set<Int>,
			val updating: Boolean,
		) : State

		data class Error(
			val day: LocalDate,
			val message: Int,
		) : State
	}

	sealed interface Label {
		data object NavigateBack : Label
	}
}