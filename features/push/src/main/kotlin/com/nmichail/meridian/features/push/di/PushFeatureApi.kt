package com.nmichail.meridian.features.push.di

import com.nmichail.meridian.features.push.domain.PushMessageSink
import com.nmichail.meridian.features.push.presentation.ui.PushChannelsInitializer
import com.nmichail.meridian.features.push.presentation.ui.PushController

interface PushFeatureApi {

	fun pushMessageSink(): PushMessageSink

	fun pushController(): PushController

	fun pushChannelsInitializer(): PushChannelsInitializer
}

interface PushFeatureHost {

	fun pushFeatureApi(): PushFeatureApi
}