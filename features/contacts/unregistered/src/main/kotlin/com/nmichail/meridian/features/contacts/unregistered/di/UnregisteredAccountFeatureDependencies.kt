package com.nmichail.meridian.features.contacts.unregistered.di

import com.nmichail.meridian.core.di.BaseDependencyHolder
import com.nmichail.meridian.core.di.DependencyHolder0
import com.nmichail.meridian.core.di.FeatureDependencies
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.features.contacts.unregistered.presentation.UnregisteredAccountRouter

interface UnregisteredAccountFeatureDependencies : FeatureDependencies {

	fun core(): CoreApi

	fun router(): UnregisteredAccountRouter
}

fun unregisteredAccountFeatureDependencies(
	core: CoreApi,
	router: UnregisteredAccountRouter,
): UnregisteredAccountFeatureDependencies = object : DependencyHolder0<UnregisteredAccountFeatureDependencies>() {

	override val block: (BaseDependencyHolder<UnregisteredAccountFeatureDependencies>) -> UnregisteredAccountFeatureDependencies =
		{ holder ->
			object : UnregisteredAccountFeatureDependencies {
				override fun core(): CoreApi = core

				override fun router(): UnregisteredAccountRouter = router

				override val dependencyHolder: BaseDependencyHolder<out FeatureDependencies> = holder
			}
		}
}.dependencies