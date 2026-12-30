package com.nmichail.meridian.features.dev.networkselection.di

import com.nmichail.meridian.core.di.BaseDependencyHolder
import com.nmichail.meridian.core.di.DependencyHolder0
import com.nmichail.meridian.core.di.FeatureDependencies
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.features.dev.networkselection.presentation.NetworkSelectionRouter

interface NetworkSelectionFeatureDependencies : FeatureDependencies {

	fun core(): CoreApi

	fun router(): NetworkSelectionRouter
}

fun networkSelectionFeatureDependencies(
	core: CoreApi,
	router: NetworkSelectionRouter,
): NetworkSelectionFeatureDependencies = object : DependencyHolder0<NetworkSelectionFeatureDependencies>() {

	override val block: (BaseDependencyHolder<NetworkSelectionFeatureDependencies>) -> NetworkSelectionFeatureDependencies =
		{ holder ->
			object : NetworkSelectionFeatureDependencies {
				override fun core(): CoreApi = core

				override fun router(): NetworkSelectionRouter = router

				override val dependencyHolder: BaseDependencyHolder<out FeatureDependencies> = holder
			}
		}
}.dependencies