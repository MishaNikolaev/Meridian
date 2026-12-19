package com.nmichail.meridian.features.push.data.service

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.nmichail.meridian.features.push.data.mapper.toEntity
import com.nmichail.meridian.features.push.di.PushFeatureHost
import com.nmichail.meridian.features.push.presentation.ui.PushController

class FirebasePushService : FirebaseMessagingService() {

	private lateinit var pushController: PushController

	override fun onCreate() {
		super.onCreate()
		pushController = (application as PushFeatureHost).pushFeatureApi().pushController()
	}

	override fun onNewToken(token: String) {
		super.onNewToken(token)
		pushController.handleNewToken()
	}

	override fun onMessageReceived(remoteMessage: RemoteMessage) {
		super.onMessageReceived(remoteMessage)
		pushController.handleMessageReceived(remoteMessage.data.toEntity())
	}

	override fun onDestroy() {
		super.onDestroy()
		if (::pushController.isInitialized) {
			pushController.handleDestroy()
		}
	}
}