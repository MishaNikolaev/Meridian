package com.nmichail.meridian.features.calls.catalog.data.api

import com.nmichail.meridian.features.calls.catalog.data.model.CallHistoryPageDto
import com.nmichail.meridian.features.calls.catalog.data.model.CallIceDto
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Query

interface CallsApi {
	@GET("api/gateway/calls/ice")
	suspend fun loadCallIce(): CallIceDto

	@GET("api/gateway/calls")
	suspend fun loadCalls(@Query("cursor") pageToken: String?): CallHistoryPageDto
}