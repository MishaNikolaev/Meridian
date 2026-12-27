package com.nmichail.meridian.features.calls.ring

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.nmichail.meridian.component.playback.RingPlayer

private const val NOTE = 71

class RingIncomingService : Service() {

	companion object {

		const val SHOW = "meridian.ring.show"
		const val STOP = "meridian.ring.stop"
		const val ANSWER = "meridian.ring.answer"
		const val DECLINE = "meridian.ring.decline"
		const val OPEN = "meridian.ring.open"
	}

	private var ring: RingPlayer? = null

	override fun onBind(intent: Intent?): IBinder? = null

	override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
		when (intent?.action) {
			SHOW            -> show(intent, startId)

			ANSWER, DECLINE -> {
				startMain(intent)
				finish(startId)
			}

			else            -> finish(startId)
		}
		return START_NOT_STICKY
	}

	override fun onDestroy() {
		ring?.close()
		ring = null
		super.onDestroy()
	}

	private fun show(intent: Intent, startId: Int) {
		val callId = intent.getStringExtra("callId").orEmpty()
		if (callId.isEmpty()) {
			finish(startId)
			return
		}
		ring?.close()
		ring = RingPlayer(this, incoming = true)
		val note = createNotification(intent)
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
			startForeground(NOTE, note, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
		} else {
			startForeground(NOTE, note)
		}
	}

	private fun startMain(intent: Intent) {
		val open = packageManager.getLaunchIntentForPackage(packageName) ?: return
		startActivity(
			open
				.setAction(intent.action)
				.putExtra("callId", intent.getStringExtra("callId"))
				.putExtra("chatId", intent.getStringExtra("chatId"))
				.putExtra("title", intent.getStringExtra("title"))
				.putExtra("personId", intent.getStringExtra("personId"))
				.putExtra("video", intent.getBooleanExtra("video", false))
				.addFlags(
					Intent.FLAG_ACTIVITY_NEW_TASK or
						Intent.FLAG_ACTIVITY_SINGLE_TOP or
						Intent.FLAG_ACTIVITY_CLEAR_TOP,
				),
		)
	}

	private fun finish(startId: Int) {
		ring?.close()
		ring = null
		stopForeground(STOP_FOREGROUND_REMOVE)
		stopSelf(startId)
	}

	private fun createNotification(intent: Intent): Notification {
		val title = intent.getStringExtra("title")
			.orEmpty()
			.ifBlank { getString(R.string.ring_incoming) }
		val manager = getSystemService(NotificationManager::class.java)
		manager.createNotificationChannel(
			NotificationChannel(
				"ring_incoming",
				getString(R.string.ring_channel),
				NotificationManager.IMPORTANCE_LOW,
			),
		)
		return NotificationCompat.Builder(this, "ring_incoming")
			.setSmallIcon(R.drawable.ic_ring_in)
			.setContentTitle(title)
			.setContentText(getString(R.string.ring_heads_up))
			.setOngoing(true)
			.setSilent(true)
			.build()
	}
}