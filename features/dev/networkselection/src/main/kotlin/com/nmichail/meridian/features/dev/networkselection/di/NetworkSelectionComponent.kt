package com.nmichail.meridian.features.dev.networkselection.di

import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.core.presentation.di.ViewModelModule
import com.nmichail.meridian.features.dev.networkselection.presentation.NetworkSelectionRouter
import dagger.BindsInstance
import dagger.Component

@PerFeature
@Component(
	dependencies = [CoreApi::class],
	modules = [NetworkSelectionModule::class, ViewModelModule::class],
)
internal interface NetworkSelectionComponent : NetworkSelectionFeatureApi {

	@Component.Factory
	interface Factory {

		fun create(core: CoreApi, @BindsInstance router: NetworkSelectionRouter): NetworkSelectionComponent
	}
}