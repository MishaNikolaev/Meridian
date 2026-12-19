package com.nmichail.meridian.shared.push.domain.usecase

import com.nmichail.meridian.shared.push.domain.entity.PushTokenCreation
import com.nmichail.meridian.shared.push.domain.repository.DeviceIdRepository
import com.nmichail.meridian.shared.push.domain.repository.PushTokenRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class SendPushTokenUseCaseTest {

	private val repository: PushTokenRepository = mock()
	private val deviceIdRepository: DeviceIdRepository = mock()
	private val useCase = SendPushTokenUseCase(
		repository = repository,
		deviceIdRepository = deviceIdRepository,
	)

	@Test
	fun `invoke EXPECT register with device id and token`() = runTest {
		whenever(repository.getToken()).thenReturn("fcm-token")
		whenever(deviceIdRepository.get()).thenReturn("device-id")

		useCase()

		verify(repository).registerPushToken(
			PushTokenCreation(
				deviceId = "device-id",
				token = "fcm-token",
			),
		)
	}
}