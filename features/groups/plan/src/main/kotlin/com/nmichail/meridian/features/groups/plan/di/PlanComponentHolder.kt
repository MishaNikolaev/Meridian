package com.nmichail.meridian.features.groups.plan.di

import com.nmichail.meridian.core.di.ComponentHolder
import com.nmichail.meridian.core.di.ComponentHolderDelegate

object PlanComponentHolder : ComponentHolder<PlanFeatureApi, PlanFeatureDependencies> {

	private val componentHolderDelegate = ComponentHolderDelegate<
		PlanFeatureApi,
		PlanFeatureDependencies,
		PlanComponent,
		> { dependencies ->
		DaggerPlanComponent.factory().create(
			dependencies.core(),
			dependencies.groups(),
			dependencies.router(),
		)
	}

	override var dependencyProvider: (() -> PlanFeatureDependencies)? by componentHolderDelegate::dependencyProvider

	override fun get(): PlanFeatureApi = componentHolderDelegate.get()

	fun clear() {
		componentHolderDelegate.clear()
	}
}