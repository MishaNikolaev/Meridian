package com.nmichail.meridian.shared.calls.data.api

import com.nmichail.meridian.shared.calls.data.dto.CallIceDto
import de.jensklingenberg.ktorfit.http.GET

interface CallIceApi {
	@GET("api/gateway/calls/ice")
	suspend fun loadCallIce(): CallIceDto
}
