package com.nmichail.meridian.features.calls.conference.data.api

import com.nmichail.meridian.features.calls.conference.data.model.ConferenceJoinDto
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path
import kotlinx.serialization.json.JsonObject

interface ConferenceApi {
	@POST("api/gateway/calls/conferences/{code}/room")
	suspend fun joinConference(@Path("code") code: String, @Body body: ConferenceJoinDto): JsonObject
}