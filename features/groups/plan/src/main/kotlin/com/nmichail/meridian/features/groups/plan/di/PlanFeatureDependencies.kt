package com.nmichail.meridian.features.groups.plan.di

import com.nmichail.meridian.core.di.BaseDependencyHolder
import com.nmichail.meridian.core.di.DependencyHolder0
import com.nmichail.meridian.core.di.FeatureDependencies
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.features.groups.plan.presentation.PlanRouter
import com.nmichail.meridian.shared.group.di.GroupSessionApi

interface PlanFeatureDependencies : FeatureDependencies {

	fun core(): CoreApi

	fun groups(): GroupSessionApi

	fun router(): PlanRouter
}

fun planFeatureDependencies(
	core: CoreApi,
	groups: GroupSessionApi,
	router: PlanRouter,
): PlanFeatureDependencies = object : DependencyHolder0<PlanFeatureDependencies>() {
	override val block: (BaseDependencyHolder<PlanFeatureDependencies>) -> PlanFeatureDependencies = { holder ->
		object : PlanFeatureDependencies {
			override fun core(): CoreApi = core

			override fun groups(): GroupSessionApi = groups

			override fun router(): PlanRouter = router

			override val dependencyHolder: BaseDependencyHolder<out FeatureDependencies> = holder
		}
	}
}.dependencies