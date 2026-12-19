package com.nmichail.meridian.shared.push.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nmichail.meridian.shared.push.domain.usecase.SendPushTokenUseCase

class FcmTokenRetryWorker(
	context: Context,
	workerParams: WorkerParameters,
	private val sendPushTokenUseCase: SendPushTokenUseCase,
) : CoroutineWorker(context, workerParams) {

	override suspend fun doWork(): Result {
		return try {
			sendPushTokenUseCase()
			Result.success()
		} catch (_: Exception) {
			Result.retry()
		}
	}
}