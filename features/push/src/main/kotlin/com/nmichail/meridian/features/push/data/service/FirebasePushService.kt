package com.nmichail.meridian.features.push.data.service

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.nmichail.meridian.features.push.data.mapper.toEntity
import com.nmichail.meridian.features.push.di.PushFeatureHost
import com.nmichail.meridian.features.push.domain.PushMessageSink

class FirebasePushService : FirebaseMessagingService() {

	private lateinit var pushMessageSink: PushMessageSink

	override fun onCreate() {
		super.onCreate()
		pushMessageSink = (application as PushFeatureHost).pushFeatureApi().pushMessageSink()
	}

	override fun onNewToken(token: String) {
		super.onNewToken(token)
		pushMessageSink.handleNewToken()
	}

	override fun onMessageReceived(remoteMessage: RemoteMessage) {
		super.onMessageReceived(remoteMessage)
		pushMessageSink.handleMessageReceived(remoteMessage.data.toEntity())
	}
}