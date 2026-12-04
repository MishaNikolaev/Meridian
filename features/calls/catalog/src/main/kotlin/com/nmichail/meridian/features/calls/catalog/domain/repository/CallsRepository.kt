package com.nmichail.meridian.features.calls.catalog.domain.repository

import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRelay
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
import com.nmichail.meridian.features.calls.conference.domain.entity.FinishedConference

interface CallsRepository {
	suspend fun loadCallIce(): CallRelay

	suspend fun loadCalls(): List<CallRecord>

	fun readFinished(userId: String): List<FinishedConference>

	fun saveFinished(userId: String, items: List<FinishedConference>)
}