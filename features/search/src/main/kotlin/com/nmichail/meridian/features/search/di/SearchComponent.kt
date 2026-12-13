package com.nmichail.meridian.features.search.di

import com.nmichail.meridian.component.photopicker.di.PhotoModule
import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.core.presentation.di.ViewModelModule
import com.nmichail.meridian.features.search.presentation.SearchRouter
import com.nmichail.meridian.shared.chat.di.ChatSessionApi
import dagger.BindsInstance
import dagger.Component

@PerFeature
@Component(
	dependencies = [CoreApi::class, ChatSessionApi::class],
	modules = [SearchFeatureModule::class, ViewModelModule::class, PhotoModule::class],
)
internal interface SearchComponent : SearchFeatureApi {

	@Component.Factory
	interface Factory {

		fun create(
			core: CoreApi,
			session: ChatSessionApi,
			@BindsInstance router: SearchRouter,
		): SearchComponent
	}
}