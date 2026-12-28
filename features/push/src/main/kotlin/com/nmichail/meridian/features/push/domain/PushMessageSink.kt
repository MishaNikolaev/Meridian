package com.nmichail.meridian.features.push.domain

import com.nmichail.meridian.features.push.domain.entity.PushDataEntity

interface PushMessageSink {

	fun handleNewToken()

	fun handleMessageReceived(data: PushDataEntity)
}
