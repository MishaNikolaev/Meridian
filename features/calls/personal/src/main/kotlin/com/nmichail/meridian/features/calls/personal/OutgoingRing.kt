package com.nmichail.meridian.features.calls.personal

import android.content.Context
import com.nmichail.meridian.component.playback.RingPlayer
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