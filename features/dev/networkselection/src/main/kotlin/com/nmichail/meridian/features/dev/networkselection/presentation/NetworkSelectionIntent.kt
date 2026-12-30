package com.nmichail.meridian.features.dev.networkselection.presentation

import com.nmichail.meridian.core.network.config.Endpoint

sealed interface NetworkSelectionIntent {

	data class SetEndpoint(
		val endpoint: Endpoint,
	) : NetworkSelectionIntent

	data object SetMock : NetworkSelectionIntent

	data object NavigateBack : NetworkSelectionIntent
}