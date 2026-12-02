package com.nmichail.meridian.features.calls.conference.presentation.compose.media

import android.content.Context
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.features.calls.conference.domain.usecase.JoinConferenceUseCase
import com.nmichail.meridian.features.calls.ring.CallService
import jakarta.inject.Inject

class ConferenceBinding @Inject constructor(
	@ApplicationContext private val context: Context,
	private val joinConferenceUseCase: JoinConferenceUseCase,
) {

	private var service: AutoCloseable? = null

	fun open(microphone: Boolean, camera: Boolean): ConferenceSession {
		close()
		service = CallService.Companion.bind(context, microphone = microphone, camera = camera)
		return try {
			ConferenceSession(
				context = context,
				joinConferenceUseCase = joinConferenceUseCase,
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