package com.nmichail.meridian.features.calls.personal.di

import com.nmichail.meridian.component.photopicker.di.PhotoModule
import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.core.presentation.di.ViewModelModule
import com.nmichail.meridian.features.calls.personal.presentation.PersonalCallRouter
import com.nmichail.meridian.shared.calls.di.PhoneSessionApi
import com.nmichail.meridian.shared.chat.di.ChatRealtimeComponent
import com.nmichail.meridian.shared.chat.di.ChatSessionApi
import com.nmichail.meridian.shared.signal.di.SignalSessionApi
import dagger.BindsInstance
import dagger.Component

@PerFeature
@Component(
	dependencies = [
		CoreApi::class,
		ChatRealtimeComponent::class,
		ChatSessionApi::class,
		PhoneSessionApi::class,
		SignalSessionApi::class,
	],
	modules = [PersonalModule::class, PhotoModule::class, ViewModelModule::class],
)
internal interface PersonalComponent : PersonalFeatureApi {

	@Component.Factory
	interface Factory {

		fun create(
			core: CoreApi,
			realtime: ChatRealtimeComponent,
			session: ChatSessionApi,
			phone: PhoneSessionApi,
			signal: SignalSessionApi,
			@BindsInstance router: PersonalCallRouter,
		): PersonalComponent
	}
}
