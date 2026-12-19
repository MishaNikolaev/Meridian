package com.nmichail.meridian.shared.push.worker

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.nmichail.meridian.shared.push.domain.usecase.SendPushTokenUseCase
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PushWorkerFactory @Inject constructor(
	private val sendPushTokenUseCase: SendPushTokenUseCase,
) : WorkerFactory() {

	override fun createWorker(
		appContext: Context,
		workerClassName: String,
		workerParameters: WorkerParameters,
	): ListenableWorker? {

		if (workerClassName != FcmTokenRetryWorker::class.java.name) {
			return null
		}

		return FcmTokenRetryWorker(
			context = appContext,
			workerParams = workerParameters,
			sendPushTokenUseCase = sendPushTokenUseCase,
		)
	}
}