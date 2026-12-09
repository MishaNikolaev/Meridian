package com.nmichail.meridian.features.contacts.unregistered.di

import com.nmichail.meridian.core.di.ComponentHolder
import com.nmichail.meridian.core.di.ComponentHolderDelegate

object UnregisteredAccountComponentHolder : ComponentHolder<
	UnregisteredAccountFeatureApi,
	UnregisteredAccountFeatureDependencies,
	> {

	private val componentHolderDelegate = ComponentHolderDelegate<
		UnregisteredAccountFeatureApi,
		UnregisteredAccountFeatureDependencies,
		UnregisteredAccountComponent,
		> { dependencies ->
		DaggerUnregisteredAccountComponent.factory().create(
			dependencies.core(),
			dependencies.router(),
		)
	}

	override var dependencyProvider: (() -> UnregisteredAccountFeatureDependencies)?
		by componentHolderDelegate::dependencyProvider

	override fun get(): UnregisteredAccountFeatureApi = componentHolderDelegate.get()

	fun clear() {
		componentHolderDelegate.clear()
	}
}