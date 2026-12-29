package com.nmichail.meridian.features.dev.networkselection.di

import com.nmichail.meridian.core.di.ComponentHolder
import com.nmichail.meridian.core.di.ComponentHolderDelegate

object NetworkSelectionComponentHolder :
	ComponentHolder<NetworkSelectionFeatureApi, NetworkSelectionFeatureDependencies> {

	private val componentHolderDelegate = ComponentHolderDelegate<
		NetworkSelectionFeatureApi,
		NetworkSelectionFeatureDependencies,
		NetworkSelectionComponent,
		> { dependencies ->
		DaggerNetworkSelectionComponent.factory().create(dependencies.core(), dependencies.router())
	}

	override var dependencyProvider: (() -> NetworkSelectionFeatureDependencies)?
		by componentHolderDelegate::dependencyProvider

	override fun get(): NetworkSelectionFeatureApi = componentHolderDelegate.get()
}