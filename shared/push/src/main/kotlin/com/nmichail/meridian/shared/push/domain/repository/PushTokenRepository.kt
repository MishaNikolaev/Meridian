package com.nmichail.meridian.shared.push.domain.repository

import com.nmichail.meridian.shared.push.domain.entity.PushTokenCreation

interface PushTokenRepository {

	suspend fun getToken(): String

	suspend fun registerPushToken(pushTokenCreation: PushTokenCreation)
}