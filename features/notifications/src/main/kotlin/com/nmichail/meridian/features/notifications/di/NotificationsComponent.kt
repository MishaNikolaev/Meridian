package com.nmichail.meridian.features.notifications.di

import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.core.presentation.di.ViewModelModule
import com.nmichail.meridian.features.notifications.presentation.NotificationsRouter
import com.nmichail.meridian.shared.calls.di.PhoneSessionApi
import com.nmichail.meridian.shared.push.di.PushApi
import dagger.BindsInstance
import dagger.Component

@PerFeature
@Component(
	dependencies = [CoreApi::class, PushApi::class, PhoneSessionApi::class],
	modules = [NotificationsFeatureModule::class, ViewModelModule::class],
)
internal interface NotificationsComponent : NotificationsFeatureApi {

	@Component.Factory
	interface Factory {

		fun create(
			core: CoreApi,
			push: PushApi,
			phone: PhoneSessionApi,
			@BindsInstance router: NotificationsRouter,
		): NotificationsComponent
	}
}