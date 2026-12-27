package com.nmichail.meridian.shared.bots.recordings.data.api

import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Path

interface RecordingApi {
	@GET("api/gateway/recordings/{id}/{format}")
	suspend fun downloadRecord(@Path("id") id: String, @Path("format") format: String): ByteArray
}