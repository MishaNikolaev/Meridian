package com.nmichail.meridian.features.dev.networkselection.data.repository

import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.features.dev.networkselection.domain.repository.MockRepository
import javax.inject.Inject

class MockRepositoryImpl @Inject constructor(
	private val networkConfig: NetworkConfig,
) : MockRepository {

	override fun setMock(state: Boolean) {
		networkConfig.setMock(state)
	}

	override fun isMock(): Boolean = networkConfig.mock
}