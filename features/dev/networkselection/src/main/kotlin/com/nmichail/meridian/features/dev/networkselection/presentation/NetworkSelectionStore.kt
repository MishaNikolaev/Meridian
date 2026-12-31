package com.nmichail.meridian.features.dev.networkselection.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.nmichail.meridian.core.network.config.Endpoint

interface NetworkSelectionStore : Store<NetworkSelectionStore.Intent, NetworkSelectionStore.State, NetworkSelectionStore.Label> {

	sealed interface Intent {
		data class SetEndpoint(
			val endpoint: Endpoint,
		) : Intent

		data object SetMock : Intent

		data object Back : Intent
	}

	sealed interface State {
		data object Initial : State

		data class Content(
			val endpoints: List<Endpoint>,
			val currentEndpoint: Endpoint,
			val mockState: Boolean,
		) : State
	}

	sealed interface Label {
		data object NavigateBack : Label

		data object RestartApp : Label
	}
}
