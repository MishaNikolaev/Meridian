package com.nmichail.meridian.features.dev.networkselection.data.repository

import com.nmichail.meridian.core.network.config.Endpoint
import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.features.dev.networkselection.domain.repository.EndpointRepository
import javax.inject.Inject

class EndpointRepositoryImpl @Inject constructor(
	private val networkConfig: NetworkConfig,
) : EndpointRepository {

	override fun getEndpoints(): List<Endpoint> = networkConfig.getEndpoints()

	override fun getCurrentEndpoint(): Endpoint = networkConfig.endpoint

	override fun setEndpoint(endpoint: Endpoint) {
		networkConfig.setEndpoint(endpoint)
	}
}