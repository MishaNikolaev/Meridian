package com.nmichail.meridian.shared.push.domain.scenario

import com.nmichail.meridian.shared.push.domain.repository.TokenRetryScheduler
import com.nmichail.meridian.shared.push.domain.usecase.SendPushTokenUseCase
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

class RegisterPushTokenScenario @Inject constructor(
	private val sendPushTokenUseCase: SendPushTokenUseCase,
	private val tokenRetryScheduler: TokenRetryScheduler,
) {

	suspend operator fun invoke() {
		try {
			sendPushTokenUseCase()
		} catch (ce: CancellationException) {
			throw ce
		} catch (_: Exception) {
			tokenRetryScheduler.scheduleRetry()
		}
	}
}