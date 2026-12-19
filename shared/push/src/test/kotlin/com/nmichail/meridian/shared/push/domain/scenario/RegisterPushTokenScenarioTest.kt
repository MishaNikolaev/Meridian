package com.nmichail.meridian.shared.push.domain.scenario

import com.nmichail.meridian.shared.push.domain.repository.TokenRetryScheduler
import com.nmichail.meridian.shared.push.domain.usecase.SendPushTokenUseCase
import com.nmichail.meridian.testutils.doThrowSafe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class RegisterPushTokenScenarioTest {

	private val sendPushTokenUseCase: SendPushTokenUseCase = mock()
	private val tokenRetryScheduler: TokenRetryScheduler = mock()

	private val registerPushTokenScenario = RegisterPushTokenScenario(
		sendPushTokenUseCase = sendPushTokenUseCase,
		tokenRetryScheduler = tokenRetryScheduler,
	)

	@Test
	fun `register push token EXPECT send push token`() = runTest {
		whenever(sendPushTokenUseCase()) doReturn Unit

		registerPushTokenScenario()

		verify(sendPushTokenUseCase).invoke()
	}

	@Test
	fun `register push token, send push token succeeded EXPECT retry not scheduled`() = runTest {
		whenever(sendPushTokenUseCase()) doReturn Unit

		registerPushTokenScenario()

		verify(tokenRetryScheduler, never()).scheduleRetry()
	}

	@Test
	fun `register push token, send push token fails EXPECT retry scheduled`() = runTest {
		whenever(sendPushTokenUseCase()) doThrowSafe RuntimeException("Registration failed")

		registerPushTokenScenario()

		verify(tokenRetryScheduler).scheduleRetry()
	}

	@Test
	fun `register push token job cancelled EXPECT cancellation exception rethrown`() = runTest {
		whenever(sendPushTokenUseCase()) doThrowSafe CancellationException("Cancelled")

		assertThrows<CancellationException> { registerPushTokenScenario() }
	}
}