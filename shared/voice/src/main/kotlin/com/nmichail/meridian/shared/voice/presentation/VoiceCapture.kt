package com.nmichail.meridian.shared.voice.presentation

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.os.SystemClock
import java.io.File

private const val SECOND = 1000L
private const val SAMPLE_RATE = 44_100
private const val BIT_RATE = 96_000
private const val FALLBACK_RATE = 16_000
private const val FALLBACK_BIT_RATE = 32_000

internal class VoiceCapture(context: Context) {
	private val context = context.applicationContext
	private var recorder: MediaRecorder? = null
	private var file: File? = null
	private var startedAt = 0L

	fun start(): Boolean {
		cancel()

		if (start(source = MediaRecorder.AudioSource.MIC, sampleRate = SAMPLE_RATE, bitRate = BIT_RATE)) {
			return true
		}
		if (start(source = MediaRecorder.AudioSource.VOICE_RECOGNITION, sampleRate = FALLBACK_RATE, bitRate = FALLBACK_BIT_RATE)) {
			return true
		}
		return start(source = MediaRecorder.AudioSource.MIC, sampleRate = FALLBACK_RATE, bitRate = FALLBACK_BIT_RATE)
	}

	private fun start(source: Int, sampleRate: Int, bitRate: Int): Boolean {
		val target = File(context.cacheDir, "voice.m4a")
		val next = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			MediaRecorder(context)
		} else {
			@Suppress("DEPRECATION")
			MediaRecorder()
		}
		return try {
			next.setAudioSource(source)
			next.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
			next.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
			next.setAudioChannels(1)
			next.setAudioSamplingRate(sampleRate)
			next.setAudioEncodingBitRate(bitRate)
			next.setOutputFile(target.absolutePath)
			next.prepare()
			next.start()
			recorder = next
			file = target
			startedAt = SystemClock.elapsedRealtime()
			true
		} catch (_: Exception) {
			next.release()
			target.delete()
			false
		}
	}

	fun level(): Int = try {
		recorder?.maxAmplitude ?: 0
	} catch (_: RuntimeException) {
		0
	}

	fun seconds(): Int {
		if (startedAt == 0L) {
			return 0
		}
		return ((SystemClock.elapsedRealtime() - startedAt) / SECOND).toInt()
	}

	fun finish(): ByteArray? {
		val voiceFile = file
		release()
		val bytes = voiceFile?.takeIf { item -> item.exists() }?.readBytes()
		voiceFile?.delete()
		return bytes?.takeIf { item -> item.isNotEmpty() }
	}

	fun cancel() {
		val voiceFile = file
		release()
		voiceFile?.delete()
	}

	private fun release() {
		val current = recorder ?: return
		recorder = null
		file = null
		try {
			current.stop()
		} catch (_: RuntimeException) {
			Unit
		}
		current.release()
	}
}