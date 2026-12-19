package com.nmichail.meridian.shared.push.data.repository

import com.nmichail.meridian.shared.push.data.api.RegisterPushTokenApi
import com.nmichail.meridian.shared.push.data.datasource.FcmTokenDataSource
import com.nmichail.meridian.shared.push.data.mapper.toModel
import com.nmichail.meridian.shared.push.domain.entity.PushTokenCreation
import com.nmichail.meridian.shared.push.domain.repository.PushTokenRepository
import javax.inject.Inject

class PushTokenRepositoryImpl @Inject constructor(
	private val fcmTokenDataSource: FcmTokenDataSource,
	private val api: RegisterPushTokenApi,
) : PushTokenRepository {

	override suspend fun getToken(): String = fcmTokenDataSource.getToken()

	override suspend fun registerPushToken(pushTokenCreation: PushTokenCreation) {
		api.registerPushToken(pushTokenCreation.toModel())
	}
}