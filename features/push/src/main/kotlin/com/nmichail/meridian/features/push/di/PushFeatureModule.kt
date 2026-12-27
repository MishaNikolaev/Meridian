package com.nmichail.meridian.features.push.di

import com.nmichail.meridian.features.push.domain.PushMessageSink
import com.nmichail.meridian.features.push.presentation.ui.PushChannelsInitializer
import com.nmichail.meridian.features.push.presentation.ui.PushChannelsInitializerImpl
import com.nmichail.meridian.features.push.presentation.ui.PushController
import com.nmichail.meridian.features.push.presentation.ui.PushView
import com.nmichail.meridian.features.push.presentation.ui.PushViewImpl
import dagger.Binds
import dagger.Module
import javax.inject.Singleton

@Module
abstract class PushFeatureModule {

	@Binds
	@Singleton
	abstract fun bindPushChannelsInitializer(impl: PushChannelsInitializerImpl): PushChannelsInitializer

	@Binds
	@Singleton
	abstract fun bindPushView(impl: PushViewImpl): PushView

	@Binds
	@Singleton
	abstract fun bindPushMessageSink(controller: PushController): PushMessageSink
}