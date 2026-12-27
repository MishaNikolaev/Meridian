package com.nmichail.meridian.features.calls.conference.domain.repository

import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceAccess
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceRecording

interface ConferenceRepository {
	suspend fun joinConference(code: String, title: String, photo: String): ConferenceAccess

	suspend fun recordStatus(code: String): ConferenceRecording

	suspend fun startRecord(code: String, title: String): ConferenceRecording

	suspend fun stopRecord(code: String): ConferenceRecording

	suspend fun plannedRecord(code: String): Boolean
}