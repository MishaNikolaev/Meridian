package com.nmichail.meridian.features.bots.botcard.di

import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.core.presentation.di.ViewModelModule
import com.nmichail.meridian.features.bots.botcard.presentation.BotCardRouter
import dagger.BindsInstance
import dagger.Component

@PerFeature
@Component(
	dependencies = [CoreApi::class],
	modules = [BotCardFeatureModule::class, ViewModelModule::class],
)
internal interface BotCardComponent : BotCardFeatureApi {

	@Component.Factory
	interface Factory {

		fun create(
			core: CoreApi,
			@BindsInstance router: BotCardRouter,
		): BotCardComponent
	}
}