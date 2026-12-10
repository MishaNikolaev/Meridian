package com.nmichail.meridian.shared.calls.domain.repository

import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference
import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference

interface ConferencesRepository {
	fun readFinished(userId: String): List<FinishedConference>

	fun saveFinished(userId: String, items: List<FinishedConference>)

	suspend fun readPlanned(userId: String): List<PlannedConference>

	suspend fun savePlanned(userId: String, items: List<PlannedConference>)
}