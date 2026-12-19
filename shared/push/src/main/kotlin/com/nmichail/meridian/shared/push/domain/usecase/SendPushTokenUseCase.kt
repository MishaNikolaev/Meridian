package com.nmichail.meridian.shared.push.domain.usecase

import com.nmichail.meridian.shared.push.domain.entity.PushTokenCreation
import com.nmichail.meridian.shared.push.domain.repository.DeviceIdRepository
import com.nmichail.meridian.shared.push.domain.repository.PushTokenRepository
import javax.inject.Inject

class SendPushTokenUseCase @Inject constructor(
	private val repository: PushTokenRepository,
	private val deviceIdRepository: DeviceIdRepository,
) {

	suspend operator fun invoke() {
		val token = repository.getToken()
		val deviceId = deviceIdRepository.get()
		val pushTokenCreation = PushTokenCreation(
			deviceId = deviceId,
			token = token,
		)
		repository.registerPushToken(pushTokenCreation)
	}
}