package com.nmichail.meridian.shared.calls.data.repository

import android.content.Context
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.shared.calls.data.dto.FinishedConferenceDto
import com.nmichail.meridian.shared.calls.data.dto.PlannedConferenceDto
import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference
import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference
import com.nmichail.meridian.shared.calls.domain.repository.ConferencesRepository
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

class ConferencesRepositoryImpl @Inject constructor(
	@ApplicationContext context: Context,
	private val json: Json,
) : ConferencesRepository {

	private companion object {
		const val PREFERENCES = "meridian_conferences"
		const val FINISHED = "finished_"
		const val PLANNED = "planned_"
	}

	private val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

	override fun readFinished(userId: String): List<FinishedConference> {
		val raw = preferences.getString(FINISHED + userId, null) ?: return emptyList()
		val conferences = try {
			json.decodeFromString<List<FinishedConferenceDto>>(raw)
		} catch (_: SerializationException) {
			return emptyList()
		}
		return conferences.map { item ->
			FinishedConference(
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
		val raw = json.encodeToString(items.map { item ->
			FinishedConferenceDto(
				title = item.title,
				participants = item.participants,
				startedAt = item.startedAt,
				endedAt = item.endedAt,
				photoId = item.photoId,
				faces = item.faces,
			)
		})
		preferences.edit().putString(FINISHED + userId, raw).apply()
	}

	override fun readPlanned(userId: String): List<PlannedConference> {
		val raw = preferences.getString(PLANNED + userId, null) ?: return emptyList()
		val conferences = try {
			json.decodeFromString<List<PlannedConferenceDto>>(raw)
		} catch (_: SerializationException) {
			return emptyList()
		}
		return conferences.map { item ->
			PlannedConference(
				code = item.code,
				title = item.title,
				details = item.details,
				photoId = item.photoId,
			)
		}
	}

	override fun savePlanned(userId: String, items: List<PlannedConference>) {
		val raw = json.encodeToString(items.map { item ->
			PlannedConferenceDto(
				code = item.code,
				title = item.title,
				details = item.details,
				photoId = item.photoId,
			)
		})
		preferences.edit().putString(PLANNED + userId, raw).apply()
	}
}
