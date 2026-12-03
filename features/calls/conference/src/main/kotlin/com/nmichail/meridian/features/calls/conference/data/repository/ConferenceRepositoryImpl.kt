package com.nmichail.meridian.features.calls.conference.data.repository

import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.features.calls.conference.data.api.ConferenceApi
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceAccess
import com.nmichail.meridian.features.calls.conference.domain.repository.ConferenceRepository
import javax.inject.Inject

class ConferenceRepositoryImpl @Inject constructor(
	private val conferences: ConferenceApi,
	private val networkConfig: NetworkConfig,
) : ConferenceRepository {

	override suspend fun joinConference(code: String): ConferenceAccess {
		val access = conferences.joinConference(code)
		return ConferenceAccess(
			url = access.url.withHost(),
			token = access.token,
		)
	}

	private fun String.withHost(): String =
		replace(Regex("localhost|127\\.0\\.0\\.1"), networkConfig.host)
}