package com.nmichail.meridian.di

import com.nmichail.meridian.features.notifications.presentation.NotificationsRouter
import com.nmichail.meridian.navigation.router.notifications.NotificationsRouterImpl
import dagger.Binds
import dagger.Module

@Module
abstract class NotificationsRoutersModule {

	@Binds
	abstract fun bindNotificationsRouter(impl: NotificationsRouterImpl): NotificationsRouter
}