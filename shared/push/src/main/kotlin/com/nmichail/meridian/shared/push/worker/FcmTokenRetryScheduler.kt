package com.nmichail.meridian.shared.push.worker

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.shared.push.domain.repository.TokenRetryScheduler
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class FcmTokenRetryScheduler @Inject constructor(
	@ApplicationContext private val context: Context,
) : TokenRetryScheduler {

	private companion object {

		const val RETRY_DELAY_MINUTES = 10L
		const val FAILURE_RETRY_DELAY_MINUTES = 10L
	}

	override fun scheduleRetry() {
		WorkManager.getInstance(context).enqueue(
			OneTimeWorkRequestBuilder<FcmTokenRetryWorker>()
				.setConstraints(
					Constraints.Builder()
						.setRequiredNetworkType(NetworkType.CONNECTED)
						.build(),
				)
				.setInitialDelay(RETRY_DELAY_MINUTES, TimeUnit.MINUTES)
				.setBackoffCriteria(
					BackoffPolicy.EXPONENTIAL,
					FAILURE_RETRY_DELAY_MINUTES,
					TimeUnit.MINUTES,
				)
				.build(),
		)
	}
}