package com.nmichail.meridian.di

import com.nmichail.meridian.features.groups.info.presentation.GroupInfoRouter
import com.nmichail.meridian.features.groups.plan.presentation.PlanRouter
import com.nmichail.meridian.features.groups.presentation.GroupRouter
import com.nmichail.meridian.navigation.router.group.GroupRouterImpl
import dagger.Binds
import dagger.Module

@Module
abstract class GroupRoutersModule {

	@Binds
	abstract fun bindGroupRouter(impl: GroupRouterImpl): GroupRouter

	@Binds
	abstract fun bindGroupInfoRouter(impl: GroupRouterImpl): GroupInfoRouter

	@Binds
	abstract fun bindPlanRouter(impl: GroupRouterImpl): PlanRouter
}