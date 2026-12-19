package com.nmichail.meridian.shared.push.data.api

import com.nmichail.meridian.shared.push.data.model.PushSettingResponse
import com.nmichail.meridian.shared.push.data.model.PushSettingsRequest
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.PUT

interface PushSettingsApi {

	@GET("api/gateway/notification/setting")
	suspend fun getSettings(): PushSettingResponse

	@PUT("api/gateway/notification/setting")
	suspend fun putSettings(@Body pushSettingsRequest: PushSettingsRequest): PushSettingResponse
}