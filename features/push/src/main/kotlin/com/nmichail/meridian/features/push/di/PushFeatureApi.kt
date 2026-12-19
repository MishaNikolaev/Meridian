package com.nmichail.meridian.features.push.di

import com.nmichail.meridian.features.push.presentation.ui.PushController
import com.nmichail.meridian.features.push.presentation.ui.PushChannelsInitializer

interface PushFeatureApi {

	fun pushController(): PushController

	fun pushChannelsInitializer(): PushChannelsInitializer
}

interface PushFeatureHost {

	fun pushFeatureApi(): PushFeatureApi
}