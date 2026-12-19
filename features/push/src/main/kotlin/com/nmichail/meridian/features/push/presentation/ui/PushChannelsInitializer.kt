package com.nmichail.meridian.features.push.presentation.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.features.push.R
import javax.inject.Inject
import javax.inject.Singleton

interface PushChannelsInitializer {

	fun createChannels()
}

@Singleton
class PushChannelsInitializerImpl @Inject constructor(
	@ApplicationContext private val context: Context,
) : PushChannelsInitializer {

	override fun createChannels() {
		createPushChannel(
			channelId = PushChannels.CHAT_CHANNEL_ID,
			channelName = context.getString(R.string.chat_channel),
		)
		createPushChannel(
			channelId = PushChannels.CALL_CHANNEL_ID,
			channelName = context.getString(R.string.call_channel),
			importance = NotificationManager.IMPORTANCE_HIGH,
		)
		createPushChannel(
			channelId = PushChannels.GROUP_CHANNEL_ID,
			channelName = context.getString(R.string.group_channel),
		)
	}

	private fun createPushChannel(
		channelId: String,
		channelName: String,
		importance: Int = NotificationManager.IMPORTANCE_DEFAULT,
	) {
		val notificationManager = context.getSystemService(NotificationManager::class.java)
		val notificationChannel = NotificationChannel(
			channelId,
			channelName,
			importance,
		)
		notificationManager.createNotificationChannel(notificationChannel)
	}
}