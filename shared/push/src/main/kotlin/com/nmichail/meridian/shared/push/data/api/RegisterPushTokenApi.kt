package com.nmichail.meridian.shared.push.data.api

import com.nmichail.meridian.shared.push.data.model.PushTokenCreationModel
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.POST

interface RegisterPushTokenApi {

	@POST("api/gateway/notification/push/token")
	suspend fun registerPushToken(@Body pushTokenCreation: PushTokenCreationModel)
}