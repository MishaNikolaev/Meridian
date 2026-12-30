package com.nmichail.meridian.features.profile.about.presentation

import com.arkivanov.mvikotlin.core.store.Store

interface AboutStore : Store<AboutStore.Intent, AboutStore.State, AboutStore.Label> {

	sealed interface Intent {
		data object Back : Intent

		data class OpenRepository(val url: String) : Intent
	}

	data object State

	sealed interface Label {
		data object NavigateBack : Label

		data class OpenRepository(val url: String) : Label
	}
}