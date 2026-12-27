package com.nmichail.meridian.features.bots.botcard.di

import com.nmichail.meridian.core.di.BaseDependencyHolder
import com.nmichail.meridian.core.di.DependencyHolder0
import com.nmichail.meridian.core.di.FeatureDependencies
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.features.bots.botcard.presentation.BotCardRouter

interface BotCardFeatureDependencies : FeatureDependencies {

	fun core(): CoreApi

	fun router(): BotCardRouter
}

fun botCardFeatureDependencies(
	core: CoreApi,
	router: BotCardRouter,
): BotCardFeatureDependencies = object : DependencyHolder0<BotCardFeatureDependencies>() {
	override val block: (BaseDependencyHolder<BotCardFeatureDependencies>) -> BotCardFeatureDependencies = { holder ->
		object : BotCardFeatureDependencies {
			override fun core(): CoreApi = core

			override fun router(): BotCardRouter = router

			override val dependencyHolder: BaseDependencyHolder<out FeatureDependencies> = holder
		}
	}
}.dependencies