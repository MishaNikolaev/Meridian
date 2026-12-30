package com.nmichail.meridian.features.dev.networkselection.domain.repository

import com.nmichail.meridian.core.network.config.Endpoint

interface EndpointRepository {

	fun getEndpoints(): List<Endpoint>

	fun getCurrentEndpoint(): Endpoint

	fun setEndpoint(endpoint: Endpoint)
}