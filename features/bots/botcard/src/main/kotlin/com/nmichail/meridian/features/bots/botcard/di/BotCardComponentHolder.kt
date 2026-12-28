package com.nmichail.meridian.features.bots.botcard.di

import com.nmichail.meridian.core.di.ComponentHolder
import com.nmichail.meridian.core.di.ComponentHolderDelegate

object BotCardComponentHolder : ComponentHolder<BotCardFeatureApi, BotCardFeatureDependencies> {

	private val componentHolderDelegate = ComponentHolderDelegate<
		BotCardFeatureApi,
		BotCardFeatureDependencies,
		BotCardComponent,
		> { dependencies ->
		DaggerBotCardComponent.factory().create(
			dependencies.core(),
			dependencies.router(),
		)
	}

	override var dependencyProvider: (() -> BotCardFeatureDependencies)? by componentHolderDelegate::dependencyProvider

	override fun get(): BotCardFeatureApi = componentHolderDelegate.get()

	fun clear() {
		componentHolderDelegate.clear()
	}
}