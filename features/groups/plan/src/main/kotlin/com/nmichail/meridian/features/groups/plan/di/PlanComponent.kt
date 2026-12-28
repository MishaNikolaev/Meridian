package com.nmichail.meridian.features.groups.plan.di

import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.core.presentation.di.ViewModelModule
import com.nmichail.meridian.features.groups.plan.presentation.PlanRouter
import com.nmichail.meridian.shared.group.di.GroupSessionApi
import dagger.BindsInstance
import dagger.Component

@PerFeature
@Component(
	dependencies = [CoreApi::class, GroupSessionApi::class],
	modules = [PlanFeatureModule::class, ViewModelModule::class],
)
internal interface PlanComponent : PlanFeatureApi {

	@Component.Factory
	interface Factory {

		fun create(
			core: CoreApi,
			groups: GroupSessionApi,
			@BindsInstance router: PlanRouter,
		): PlanComponent
	}
}