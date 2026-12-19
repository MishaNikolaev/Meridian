package com.nmichail.meridian.shared.push.data.datasource

import com.google.firebase.messaging.FirebaseMessaging
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

interface FcmTokenDataSource {

	suspend fun getToken(): String
}

class FcmTokenDataSourceImpl @Inject constructor() : FcmTokenDataSource {

	override suspend fun getToken(): String = FirebaseMessaging.getInstance().token.await()
}