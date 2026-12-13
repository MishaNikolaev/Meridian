package com.nmichail.meridian.component.playback

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val NOTE = 42
private const val PROGRESS_UPDATE_INTERVAL_MS = 250L

class MediaPlaybackService : Service() {
	companion object {
		internal const val PLAY = "media-play"
		internal const val PAUSE = "media-pause"
		internal const val RESUME = "media-resume"
		internal const val MEDIA_ID = "media-id"
		internal const val MEDIA_PATH = "media-path"
		internal const val MEDIA_VIDEO = "media-video"
	}

	private var player: MediaPlayer? = null
	private var focus: AudioFocusRequest? = null
	private var clip = ""
	private var video = false
	private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
	private var clockJob: Job? = null

	override fun onBind(intent: Intent?): IBinder? = null

	override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
		when (intent?.action) {
			PLAY -> play(
				id = intent.getStringExtra(MEDIA_ID).orEmpty(),
				path = intent.getStringExtra(MEDIA_PATH).orEmpty(),
				video = intent.getBooleanExtra(MEDIA_VIDEO, false),
			)
			PAUSE -> pause()
			RESUME -> resume()
			else -> play(id = "", path = "", video = false)
		}
		return START_NOT_STICKY
	}

	override fun onDestroy() {
		release()
		scope.cancel()
		MediaPlayback.setPhase(id = "", playing = false, position = 0)
		super.onDestroy()
	}

	private fun play(id: String, path: String, video: Boolean) {
		fun fail(next: MediaPlayer) {
			if (player === next) {
				release()
			} else {
				next.release()
			}
			MediaPlayback.setPhase(id = "", playing = false, position = 0)
			stopForeground(STOP_FOREGROUND_REMOVE)
			stopSelf()
		}
		if (id.isEmpty() || path.isEmpty()) {
			MediaPlayback.setPhase(id = "", playing = false, position = 0)
			foreground(playing = false)
			stopForeground(STOP_FOREGROUND_REMOVE)
			stopSelf()
			return
		}

		if (MediaPlayback.callActive) {
			foreground(playing = false)
			MediaPlayback.setPhase(id = clip, playing = false, position = MediaPlayback.phase.value.position)
			if (player == null) {
				stopSelf()
			}
			return
		}

		release()
		this.video = video
		foreground(playing = true)
		val next = MediaPlayer()
		var file: FileInputStream? = null
		try {
			file = FileInputStream(File(path))
			next.setAudioAttributes(if (video) movie() else speech())
			next.setDataSource(file.fd)
			next.setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
			next.setOnCompletionListener {
				MediaPlayback.markListened(clip)
				MediaPlayback.setPhase(id = "", playing = false, position = 0)
				release()
				stopForeground(STOP_FOREGROUND_REMOVE)
				stopSelf()
			}
			next.prepare()
			player = next
			clip = id
			resume()
		} catch (e: Exception) {
			when (e) {
				is IOException, is IllegalStateException, is IllegalArgumentException -> fail(next)
				else -> throw e
			}
		} finally {
			file?.close()
		}
	}

	private fun pause() {
		clockJob?.cancel()
		foreground(playing = false)
		val current = player ?: return
		val going = try {
			current.isPlaying
		} catch (_: IllegalStateException) {
			false
		}
		if (going) {
			current.pause()
		}
		val position = try {
			current.currentPosition
		} catch (_: IllegalStateException) {
			MediaPlayback.phase.value.position
		}
		MediaPlayback.setPhase(id = clip, playing = false, position = position)
	}

	private fun resume() {
		val current = player ?: return
		if (MediaPlayback.callActive || !listen()) {
			pause()
			return
		}
		current.start()
		foreground(playing = true)
		MediaPlayback.setPhase(id = clip, playing = true, position = MediaPlayback.phase.value.position)
		clockJob?.cancel()
		clockJob = scope.launch {
			while (isActive) {
				val media = player ?: return@launch
				val position = try {
					media.currentPosition
				} catch (_: IllegalStateException) {
					return@launch
				}
				MediaPlayback.setPhase(id = clip, playing = true, position = position)
				delay(timeMillis = PROGRESS_UPDATE_INTERVAL_MS)
			}
		}
	}

	private fun listen(): Boolean {
		val manager = getSystemService(AudioManager::class.java)
		val request = focus ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
			.setAudioAttributes(track())
			.setWillPauseWhenDucked(true)
			.setOnAudioFocusChangeListener { change ->
				if (change < 0) {
					pause()
				}
			}
			.build()
		focus = request
		return manager.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
	}

	private fun track(): AudioAttributes = if (video) movie() else speech()

	private fun release() {
		clockJob?.cancel()
		player?.release()
		player = null
		val manager = getSystemService(AudioManager::class.java)
		focus?.let { request -> manager.abandonAudioFocusRequest(request) }
		focus = null
	}

	private fun foreground(playing: Boolean) {
		val manager = getSystemService(NotificationManager::class.java)
		val channel = NotificationChannel("playback", getString(R.string.playback_title), NotificationManager.IMPORTANCE_LOW)
		manager.createNotificationChannel(channel)
		val action = if (playing) PAUSE else RESUME
		val label = getString(if (playing) R.string.playback_pause else R.string.playback_play)
		val pending = PendingIntent.getService(
			this,
			if (playing) 1 else 2,
			Intent(this, MediaPlaybackService::class.java).setAction(action),
			PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
		)
		val note = Notification.Builder(this, "playback")
			.setSmallIcon(R.drawable.ic_playback_status)
			.setContentTitle(getString(R.string.playback_title))
			.setOngoing(true)
			.addAction(Notification.Action.Builder(null, label, pending).build())
			.build()
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
			startForeground(NOTE, note, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
		} else {
			startForeground(NOTE, note)
		}
	}
}

private fun speech(): AudioAttributes = AudioAttributes.Builder()
	.setUsage(AudioAttributes.USAGE_MEDIA)
	.setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
	.build()

private fun movie(): AudioAttributes = AudioAttributes.Builder()
	.setUsage(AudioAttributes.USAGE_MEDIA)
	.setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
	.build()
