package com.nmichail.meridian.features.calls.ring

import android.content.Context
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

class RingPlayer(
	context: Context,
	incoming: Boolean,
) : AutoCloseable {

	private val ringtone: Ringtone?
	private val vibrator: Vibrator?

	init {
		val app = context.applicationContext
		val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
		ringtone = uri?.let { RingtoneManager.getRingtone(app, it) }
		ringtone?.audioAttributes = AudioAttributes.Builder()
			.setUsage(
				if (incoming) {
					AudioAttributes.USAGE_NOTIFICATION_RINGTONE
				} else {
					AudioAttributes.USAGE_VOICE_COMMUNICATION_SIGNALLING
				},
			)
			.setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
			.build()
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
			ringtone?.isLooping = true
		}
		ringtone?.play()
		vibrator = if (incoming) app.getSystemService(Vibrator::class.java) else null
		@Suppress("MagicNumber")
		vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0L, 800L, 400L, 800L), 0))
	}

	override fun close() {
		ringtone?.stop()
		vibrator?.cancel()
	}
}

fun playCallEnd(context: Context) {
	val app = context.applicationContext
	val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) ?: return
	val tone = RingtoneManager.getRingtone(app, uri) ?: return
	tone.audioAttributes = AudioAttributes.Builder()
		.setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
		.setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
		.build()
	tone.play()
}