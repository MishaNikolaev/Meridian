package com.nmichail.meridian.features.calls.conference.domain.repository

import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceAccess

interface ConferenceRepository {
	suspend fun joinConference(code: String, title: String, photo: String): ConferenceAccess
}