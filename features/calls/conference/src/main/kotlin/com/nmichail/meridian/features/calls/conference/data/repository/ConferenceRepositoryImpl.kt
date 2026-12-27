package com.nmichail.meridian.features.calls.conference.data.repository

import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.features.calls.conference.data.api.ConferenceApi
import com.nmichail.meridian.features.calls.conference.data.model.ConferenceJoinDto
import com.nmichail.meridian.features.calls.conference.data.model.RecordingStartDto
import com.nmichail.meridian.features.calls.conference.data.model.RecordingStatusDto
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceAccess
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceRecording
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

	override suspend fun recordStatus(code: String): ConferenceRecording {
		return conferences.recordStatus(code).recording()
	}

	override suspend fun startRecord(code: String, title: String): ConferenceRecording {
		return conferences.startRecord(code, RecordingStartDto(title = title)).recording()
	}

	override suspend fun stopRecord(code: String): ConferenceRecording {
		return conferences.stopRecord(code).recording()
	}

	override suspend fun plannedRecord(code: String): Boolean {
		return conferences.loadPlanned().any { plan -> plan.code == code && plan.record }
	}

	private fun RecordingStatusDto.recording(): ConferenceRecording {
		return ConferenceRecording(recording = recording, id = id)
	}

	private fun JsonObject.text(name: String): String {
		val value = this[name] as? JsonPrimitive ?: return ""
		return value.contentOrNull.orEmpty()
	}

	private fun String.withHost(): String =
		replace(Regex("localhost|127\\.0\\.0\\.1"), networkConfig.host)
}