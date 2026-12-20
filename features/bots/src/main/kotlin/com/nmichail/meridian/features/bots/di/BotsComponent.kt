package com.nmichail.meridian.features.bots.di

import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.core.presentation.di.ViewModelModule
import com.nmichail.meridian.features.bots.presentation.BotsRouter
import dagger.BindsInstance
import dagger.Component

@PerFeature
@Component(
	dependencies = [CoreApi::class],
	modules = [BotsModule::class, ViewModelModule::class],
)
internal interface BotsComponent : BotsFeatureApi {

	@Component.Factory
	interface Factory {

		fun create(
			core: CoreApi,
			@BindsInstance router: BotsRouter,
		): BotsComponent
	}
}