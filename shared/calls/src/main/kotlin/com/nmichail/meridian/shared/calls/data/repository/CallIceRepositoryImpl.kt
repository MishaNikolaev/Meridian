package com.nmichail.meridian.shared.calls.data.repository

import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.shared.calls.data.api.CallIceApi
import com.nmichail.meridian.shared.calls.domain.entity.CallRelay
import com.nmichail.meridian.shared.calls.domain.repository.CallIceRepository
import javax.inject.Inject

class CallIceRepositoryImpl @Inject constructor(
	private val ice: CallIceApi,
	private val networkConfig: NetworkConfig,
) : CallIceRepository {

	override suspend fun loadCallIce(): CallRelay {
		val relay = ice.loadCallIce()
		return CallRelay(
			stunServer = relay.stunUrl.withHost(),
			turnServer = relay.turnUrl.withHost(),
			username = relay.turnUsername,
			password = relay.turnPassword,
		)
	}

	private fun String.withHost(): String =
		replace(Regex("localhost|127\\.0\\.0\\.1"), networkConfig.host)
}