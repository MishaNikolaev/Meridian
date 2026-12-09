package com.nmichail.meridian.features.contacts.unregistered.di

import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.core.presentation.di.ViewModelModule
import com.nmichail.meridian.features.contacts.unregistered.presentation.UnregisteredAccountRouter
import dagger.BindsInstance
import dagger.Component

@PerFeature
@Component(
	dependencies = [CoreApi::class],
	modules = [UnregisteredAccountFeatureModule::class, ViewModelModule::class],
)
internal interface UnregisteredAccountComponent : UnregisteredAccountFeatureApi {

	@Component.Factory
	interface Factory {

		fun create(
			core: CoreApi,
			@BindsInstance router: UnregisteredAccountRouter,
		): UnregisteredAccountComponent
	}
}