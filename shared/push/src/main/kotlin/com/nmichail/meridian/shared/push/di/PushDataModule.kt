package com.nmichail.meridian.shared.push.di

import com.google.firebase.installations.FirebaseInstallations
import com.nmichail.meridian.shared.push.data.api.PushSettingsApi
import com.nmichail.meridian.shared.push.data.api.RegisterPushTokenApi
import com.nmichail.meridian.shared.push.data.api.createPushSettingsApi
import com.nmichail.meridian.shared.push.data.api.createRegisterPushTokenApi
import com.nmichail.meridian.shared.push.data.datasource.DeviceIdDataSource
import com.nmichail.meridian.shared.push.data.datasource.DeviceIdDataSourceImpl
import com.nmichail.meridian.shared.push.data.datasource.FcmTokenDataSource
import com.nmichail.meridian.shared.push.data.datasource.FcmTokenDataSourceImpl
import com.nmichail.meridian.shared.push.data.datasource.NotificationFeedDataSource
import com.nmichail.meridian.shared.push.data.datasource.NotificationFeedDataSourceImpl
import com.nmichail.meridian.shared.push.data.repository.ChatNotificationSettingsRepositoryImpl
import com.nmichail.meridian.shared.push.data.repository.DeviceIdRepositoryImpl
import com.nmichail.meridian.shared.push.data.repository.NotificationFeedRepositoryImpl
import com.nmichail.meridian.shared.push.data.repository.PushSettingsRepositoryImpl
import com.nmichail.meridian.shared.push.data.repository.PushTokenRepositoryImpl
import com.nmichail.meridian.shared.push.domain.repository.ChatNotificationSettingsRepository
import com.nmichail.meridian.shared.push.domain.repository.DeviceIdRepository
import com.nmichail.meridian.shared.push.domain.repository.NotificationFeedRepository
import com.nmichail.meridian.shared.push.domain.repository.PushSettingsRepository
import com.nmichail.meridian.shared.push.domain.repository.PushTokenRepository
import com.nmichail.meridian.shared.push.domain.repository.TokenRetryScheduler
import com.nmichail.meridian.shared.push.worker.FcmTokenRetryScheduler
import dagger.Binds
import dagger.Module
import dagger.Provides
import de.jensklingenberg.ktorfit.Ktorfit
import javax.inject.Singleton

@Module
abstract class PushDataModule {

	companion object {

		@Provides
		@Singleton
		@JvmStatic
		fun provideFirebaseInstallations(): FirebaseInstallations = FirebaseInstallations.getInstance()

		@Provides
		@Singleton
		@JvmStatic
		fun provideRegisterPushTokenApi(ktorfit: Ktorfit): RegisterPushTokenApi =
			ktorfit.createRegisterPushTokenApi()

		@Provides
		@Singleton
		@JvmStatic
		fun providePushSettingsApi(ktorfit: Ktorfit): PushSettingsApi =
			ktorfit.createPushSettingsApi()
	}

	@Binds
	@Singleton
	abstract fun bindFcmTokenDataSource(impl: FcmTokenDataSourceImpl): FcmTokenDataSource

	@Binds
	@Singleton
	abstract fun bindDeviceIdDataSource(impl: DeviceIdDataSourceImpl): DeviceIdDataSource

	@Binds
	@Singleton
	abstract fun bindNotificationFeedDataSource(impl: NotificationFeedDataSourceImpl): NotificationFeedDataSource

	@Binds
	@Singleton
	abstract fun bindPushTokenRepository(impl: PushTokenRepositoryImpl): PushTokenRepository

	@Binds
	@Singleton
	abstract fun bindDeviceIdRepository(impl: DeviceIdRepositoryImpl): DeviceIdRepository

	@Binds
	@Singleton
	abstract fun bindPushSettingsRepository(impl: PushSettingsRepositoryImpl): PushSettingsRepository

	@Binds
	@Singleton
	abstract fun bindTokenRetryScheduler(impl: FcmTokenRetryScheduler): TokenRetryScheduler

	@Binds
	@Singleton
	abstract fun bindNotificationFeedRepository(impl: NotificationFeedRepositoryImpl): NotificationFeedRepository

	@Binds
	@Singleton
	abstract fun bindChatNotificationSettingsRepository(
		impl: ChatNotificationSettingsRepositoryImpl,
	): ChatNotificationSettingsRepository
}