package com.nmichail.meridian.features.groups.plan.di

import androidx.lifecycle.ViewModel
import com.nmichail.meridian.component.photopicker.di.PhotoModule
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.groups.plan.presentation.PlanViewModel
import com.nmichail.meridian.shared.bots.atlassian.di.AtlassianModule
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module(includes = [PhotoModule::class, AtlassianModule::class])
abstract class PlanFeatureModule {

	@Binds
	@IntoMap
	@ViewModelKey(PlanViewModel::class)
	abstract fun bindPlanViewModel(viewModel: PlanViewModel): ViewModel
}