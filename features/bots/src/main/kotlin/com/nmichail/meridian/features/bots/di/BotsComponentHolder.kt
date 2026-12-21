package com.nmichail.meridian.features.bots.di

import com.nmichail.meridian.core.di.ComponentHolder
import com.nmichail.meridian.core.di.ComponentHolderDelegate

object BotsComponentHolder : ComponentHolder<BotsFeatureApi, BotsFeatureDependencies> {

	private val componentHolderDelegate = ComponentHolderDelegate<
		BotsFeatureApi,
		BotsFeatureDependencies,
		BotsComponent,
		> { dependencies ->
		DaggerBotsComponent.factory().create(
			dependencies.core(),
			dependencies.router(),
		)
	}

	override var dependencyProvider: (() -> BotsFeatureDependencies)? by componentHolderDelegate::dependencyProvider

	override fun get(): BotsFeatureApi = componentHolderDelegate.get()

	fun clear() {
		componentHolderDelegate.clear()
	}
}