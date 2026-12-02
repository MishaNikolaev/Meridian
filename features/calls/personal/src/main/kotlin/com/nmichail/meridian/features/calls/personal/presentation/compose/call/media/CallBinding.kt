package com.nmichail.meridian.features.calls.personal.presentation.compose.call.media

import android.content.Context
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRelay
import com.nmichail.meridian.features.calls.conference.data.media.CallService
import javax.inject.Inject

class CallBinding @Inject constructor(
	@ApplicationContext private val context: Context,
) {

	private var service: AutoCloseable? = null

	fun open(
		video: Boolean,
		ice: CallRelay,
		onSignal: (String) -> Unit,
		onRemoteVideo: () -> Unit,
	): CallConnection {
		close()
		service = CallService.bind(context, microphone = true, camera = video)
		return try {
			CallConnection(
				context = context,
				video = video,
				ice = ice,
				onSignal = onSignal,
				onRemoteVideo = onRemoteVideo,
			)
		} catch (error: Exception) {
			close()
			throw error
		}
	}

	fun close() {
		service?.close()
		service = null
	}
}
