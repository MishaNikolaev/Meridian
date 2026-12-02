package com.nmichail.meridian.features.calls.ring

import android.content.Context
import com.nmichail.meridian.core.di.ApplicationContext
import javax.inject.Inject

class OutgoingRing @Inject constructor(
	@ApplicationContext private val context: Context,
) {

	private var player: RingPlayer? = null

	fun start() {
		if (player != null) {
			return
		}
		player = RingPlayer(context, incoming = false)
	}

	fun stop() {
		player?.close()
		player = null
	}
}