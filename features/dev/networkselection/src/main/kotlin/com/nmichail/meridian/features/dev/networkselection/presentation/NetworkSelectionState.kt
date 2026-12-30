package com.nmichail.meridian.features.dev.networkselection.presentation

import com.nmichail.meridian.core.network.config.Endpoint

data class NetworkSelectionState(
	val endpoints: List<Endpoint>,
	val currentEndpoint: Endpoint,
	val mockState: Boolean,
)