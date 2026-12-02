package com.nmichail.meridian.features.calls.conference.data.api

import com.nmichail.meridian.features.calls.conference.data.model.ConferenceAccessDto
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path

interface ConferenceApi {
	@POST("api/gateway/calls/conferences/{code}/room")
	suspend fun joinConference(@Path("code") code: String): ConferenceAccessDto
}