package com.nmichail.meridian.features.calls.personal.di

import com.nmichail.meridian.core.di.ComponentHolder
import com.nmichail.meridian.core.di.ComponentHolderDelegate

object PersonalComponentHolder : ComponentHolder<PersonalFeatureApi, PersonalFeatureDependencies> {

	private val componentHolderDelegate = ComponentHolderDelegate<
		PersonalFeatureApi,
		PersonalFeatureDependencies,
		PersonalComponent,
		> { dependencies ->
		DaggerPersonalComponent.factory().create(
			dependencies.core(),
			dependencies.realtime(),
			dependencies.session(),
			dependencies.phone(),
			dependencies.signal(),
			dependencies.router(),
		)
	}

	override var dependencyProvider: (() -> PersonalFeatureDependencies)? by componentHolderDelegate::dependencyProvider

	override fun get(): PersonalFeatureApi = componentHolderDelegate.get()

	fun clear() {
		componentHolderDelegate.clear()
	}
}