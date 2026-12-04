package com.nmichail.meridian.features.calls.conference.data.repository

import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.features.calls.conference.data.api.ConferenceApi
import com.nmichail.meridian.features.calls.conference.data.model.ConferenceJoinDto
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceAccess
import com.nmichail.meridian.features.calls.conference.domain.repository.ConferenceRepository
import javax.inject.Inject
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

class ConferenceRepositoryImpl @Inject constructor(
	private val conferences: ConferenceApi,
	private val networkConfig: NetworkConfig,
) : ConferenceRepository {

	override suspend fun joinConference(code: String, title: String, photo: String): ConferenceAccess {
		val access = conferences.joinConference(code, ConferenceJoinDto(title = title, photo = photo))
		return ConferenceAccess(
			url = access.text("url").withHost(),
			token = access.text("token"),
			title = access.text("title"),
			photo = access.text("photo"),
		)
	}

	private fun JsonObject.text(name: String): String {
		val value = this[name] as? JsonPrimitive ?: return ""
		return value.contentOrNull.orEmpty()
	}

	private fun String.withHost(): String =
		replace(Regex("localhost|127\\.0\\.0\\.1"), networkConfig.host)
}