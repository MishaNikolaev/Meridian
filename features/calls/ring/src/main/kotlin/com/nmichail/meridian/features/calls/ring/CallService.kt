package com.nmichail.meridian.features.calls.ring

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.ServiceInfo
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.nmichail.meridian.component.playback.MediaPlayback

private const val NOTE = 72

class CallService : Service() {

	companion object {
		fun bind(context: Context, microphone: Boolean, camera: Boolean): AutoCloseable {
			val connection = object : ServiceConnection {
				override fun onServiceConnected(name: ComponentName, service: IBinder) = Unit
				override fun onServiceDisconnected(name: ComponentName) = Unit
			}
			val intent = Intent(context, CallService::class.java)
				.putExtra("microphone", microphone)
				.putExtra("camera", camera)
			val bound = context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
			return AutoCloseable {
				if (bound) {
					context.unbindService(connection)
				}
			}
		}
	}

	override fun onBind(intent: Intent): IBinder {
		MediaPlayback.setCallActive(this, active = true)
		ServiceCompat.startForeground(this, NOTE, notification(), foregroundTypes(intent))
		return Binder()
	}

	override fun onDestroy() {
		stopForeground(STOP_FOREGROUND_REMOVE)
		MediaPlayback.setCallActive(this, active = false)
		super.onDestroy()
	}

	private fun foregroundTypes(intent: Intent): Int {
		if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
			return ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
		}
		var types = 0
		if (intent.getBooleanExtra("microphone", false)) {
			types = types or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
		}
		if (intent.getBooleanExtra("camera", false)) {
			types = types or ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
		}
		return if (types == 0) ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK else types
	}

	private fun notification(): Notification {
		val title = getString(R.string.calls_active)
		val manager = getSystemService(NotificationManager::class.java)
		manager.createNotificationChannel(NotificationChannel("active_calls", title, NotificationManager.IMPORTANCE_LOW))
		val launch = packageManager.getLaunchIntentForPackage(packageName)
		val open = launch?.let { intent ->
			intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
			PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
		}
		return NotificationCompat.Builder(this, "active_calls")
			.setSmallIcon(R.drawable.ic_call_mic_light)
			.setContentTitle(title)
			.setContentIntent(open)
			.setCategory(NotificationCompat.CATEGORY_CALL)
			.setOngoing(true)
			.build()
	}
}