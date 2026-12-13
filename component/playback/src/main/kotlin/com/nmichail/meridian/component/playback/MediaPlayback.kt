package com.nmichail.meridian.component.playback

import android.content.Context
import android.content.Intent
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object MediaPlayback {
	private val state = MutableStateFlow(MediaPhase(id = "", playing = false, position = 0, listenedId = emptySet()))
	val phase: StateFlow<MediaPhase> = state

	internal var callActive = false
		private set

	fun setCallActive(context: Context, active: Boolean) {
		callActive = active
		if (active && state.value.playing) {
			pause(context)
		}
	}

	fun play(context: Context, id: String, bytes: ByteArray, mime: String) {
		if (id.isEmpty() || bytes.isEmpty() || callActive) {
			return
		}
		val video = mime.video()
		state.value = state.value.copy(id = id, playing = true, position = 0)
		val file = File(context.cacheDir, "media-$id.${if (video) "mp4" else "m4a"}")
		file.writeBytes(bytes)
		send(context, MediaPlaybackService.PLAY, id, file.absolutePath, video)
	}

	fun pause(context: Context) {
		state.value = state.value.copy(playing = false)
		send(context, MediaPlaybackService.PAUSE, "", "", video = false)
	}

	fun resume(context: Context) {
		if (callActive) {
			return
		}
		state.value = state.value.copy(playing = true)
		send(context, MediaPlaybackService.RESUME, "", "", video = false)
	}

	internal fun setPhase(id: String, playing: Boolean, position: Int) {
		state.value = state.value.copy(id = id, playing = playing, position = position)
	}

	internal fun markListened(id: String) {
		if (id.isEmpty()) {
			return
		}
		state.value = state.value.copy(listenedId = state.value.listenedId + id)
	}

	private fun send(context: Context, action: String, id: String, path: String, video: Boolean) {
		val intent = Intent(context, MediaPlaybackService::class.java)
		intent.action = action
		intent.putExtra(MediaPlaybackService.MEDIA_ID, id)
		intent.putExtra(MediaPlaybackService.MEDIA_PATH, path)
		intent.putExtra(MediaPlaybackService.MEDIA_VIDEO, video)
		try {
			context.startForegroundService(intent)
		} catch (_: IllegalStateException) {
			state.value = state.value.copy(id = "", playing = false, position = 0)
		} catch (_: SecurityException) {
			state.value = state.value.copy(id = "", playing = false, position = 0)
		}
	}
}

internal fun String.video(): Boolean = substringBefore(";").lowercase().startsWith("video/")