package com.nmichail.meridian.shared.calls.data.api

import com.nmichail.meridian.shared.calls.data.dto.PlannedConferenceDto
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST

interface PlannedApi {
	@GET("api/gateway/calls/conferences")
	suspend fun loadPlanned(): List<PlannedConferenceDto>

	@POST("api/gateway/calls/conferences")
	suspend fun savePlanned(@Body body: PlannedConferenceDto): PlannedConferenceDto
}
