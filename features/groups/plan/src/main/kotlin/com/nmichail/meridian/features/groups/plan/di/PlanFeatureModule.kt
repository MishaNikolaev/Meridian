package com.nmichail.meridian.features.groups.plan.di

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.component.photopicker.di.PhotoModule
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.groups.plan.presentation.PlanViewModel
import com.nmichail.meridian.shared.bots.atlassian.di.AtlassianModule
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap

@Module(includes = [PhotoModule::class, AtlassianModule::class])
abstract class PlanFeatureModule {

	companion object {

		@Provides
		@JvmStatic
		fun provideStoreFactory(): StoreFactory = DefaultStoreFactory()
	}

	@Binds
	@IntoMap
	@ViewModelKey(PlanViewModel::class)
	abstract fun bindPlanViewModel(viewModel: PlanViewModel): ViewModel
}