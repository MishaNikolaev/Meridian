package com.nmichail.meridian.shared.calls.data.repository

import android.content.Context
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.shared.calls.data.api.PlannedApi
import com.nmichail.meridian.shared.calls.data.dto.FinishedConferenceDto
import com.nmichail.meridian.shared.calls.data.dto.PlannedConferenceDto
import com.nmichail.meridian.shared.calls.data.mapper.toConference
import com.nmichail.meridian.shared.calls.data.mapper.toDto
import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference
import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference
import com.nmichail.meridian.shared.calls.domain.repository.ConferencesRepository
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

class ConferencesRepositoryImpl @Inject constructor(
	@ApplicationContext context: Context,
	private val json: Json,
	private val plannedApi: PlannedApi,
) : ConferencesRepository {

	private companion object {
		const val PREFERENCES = "meridian_conferences"
		const val FINISHED = "finished_"
		const val PLANNED = "planned_"
	}

	private val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

	override fun readFinished(userId: String): List<FinishedConference> {
		val finishedJson = preferences.getString(FINISHED + userId, null) ?: return emptyList()
		val conferences = try {
			json.decodeFromString<List<FinishedConferenceDto>>(finishedJson)
		} catch (_: SerializationException) {
			return emptyList()
		}
		return conferences.map { item ->
			FinishedConference(
				code = item.code,
				title = item.title,
				participants = item.participants,
				startedAt = item.startedAt,
				endedAt = item.endedAt,
				photoId = item.photoId,
				faces = item.faces,
			)
		}
	}

	override fun saveFinished(userId: String, items: List<FinishedConference>) {
		val finishedJson = json.encodeToString(items.map { item ->
			FinishedConferenceDto(
				code = item.code,
				title = item.title,
				participants = item.participants,
				startedAt = item.startedAt,
				endedAt = item.endedAt,
				photoId = item.photoId,
				faces = item.faces,
			)
		})
		preferences.edit().putString(FINISHED + userId, finishedJson).apply()
	}

	override suspend fun readPlanned(userId: String): List<PlannedConference> {
		val local = readLocal(userId)
		val remote = try {
			plannedApi.loadPlanned().map { item -> item.toConference() }
		} catch (_: Exception) {
			return local
		}
		val codes = remote.map { item -> item.code }.toSet()
		return remote + local.filter { item -> item.code !in codes }
	}

	override suspend fun savePlanned(userId: String, items: List<PlannedConference>) {
		writeLocal(userId, items)
		items
			.filter { item -> item.organizerId.isBlank() || item.organizerId == userId }
			.forEach { item -> plannedApi.savePlanned(item.toDto(userId)) }
	}

	private fun readLocal(userId: String): List<PlannedConference> {
		val plannedJson = preferences.getString(PLANNED + userId, null) ?: return emptyList()
		val conferences = try {
			json.decodeFromString<List<PlannedConferenceDto>>(plannedJson)
		} catch (_: SerializationException) {
			return emptyList()
		}
		return conferences.map { item -> item.toConference() }
	}

	private fun writeLocal(userId: String, items: List<PlannedConference>) {
		val plannedJson = json.encodeToString(items.map { item -> item.toDto(userId) })
		preferences.edit().putString(PLANNED + userId, plannedJson).apply()
	}
}
