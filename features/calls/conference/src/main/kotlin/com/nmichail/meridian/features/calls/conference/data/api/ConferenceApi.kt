package com.nmichail.meridian.features.calls.conference.data.api

import com.nmichail.meridian.features.calls.conference.data.model.ConferenceJoinDto
import com.nmichail.meridian.features.calls.conference.data.model.ConferencePlanDto
import com.nmichail.meridian.features.calls.conference.data.model.RecordingStartDto
import com.nmichail.meridian.features.calls.conference.data.model.RecordingStatusDto
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path
import kotlinx.serialization.json.JsonObject

interface ConferenceApi {
	@POST("api/gateway/calls/conferences/{code}/room")
	suspend fun joinConference(@Path("code") code: String, @Body body: ConferenceJoinDto): JsonObject

	@GET("api/gateway/calls/conferences/{code}/record")
	suspend fun recordStatus(@Path("code") code: String): RecordingStatusDto

	@POST("api/gateway/calls/conferences/{code}/record")
	suspend fun startRecord(@Path("code") code: String, @Body body: RecordingStartDto): RecordingStatusDto

	@POST("api/gateway/calls/conferences/{code}/record/stop")
	suspend fun stopRecord(@Path("code") code: String): RecordingStatusDto

	@GET("api/gateway/calls/conferences")
	suspend fun loadPlanned(): List<ConferencePlanDto>
}