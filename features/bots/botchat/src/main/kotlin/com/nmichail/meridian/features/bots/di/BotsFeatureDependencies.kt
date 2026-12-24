package com.nmichail.meridian.features.bots.di

import com.nmichail.meridian.core.di.BaseDependencyHolder
import com.nmichail.meridian.core.di.DependencyHolder0
import com.nmichail.meridian.core.di.FeatureDependencies
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.features.bots.presentation.BotsRouter

interface BotsFeatureDependencies : FeatureDependencies {

	fun core(): CoreApi

	fun router(): BotsRouter
}

fun botsFeatureDependencies(
	core: CoreApi,
	router: BotsRouter,
): BotsFeatureDependencies = object : DependencyHolder0<BotsFeatureDependencies>() {
	override val block: (BaseDependencyHolder<BotsFeatureDependencies>) -> BotsFeatureDependencies = { holder ->
		object : BotsFeatureDependencies {
			override fun core(): CoreApi = core

			override fun router(): BotsRouter = router

			override val dependencyHolder: BaseDependencyHolder<out FeatureDependencies> = holder
		}
	}
}.dependencies