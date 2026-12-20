package com.nmichail.meridian.features.notifications.di

import com.nmichail.meridian.core.di.ComponentHolder
import com.nmichail.meridian.core.di.ComponentHolderDelegate

object NotificationsComponentHolder : ComponentHolder<NotificationsFeatureApi, NotificationsFeatureDependencies> {

	private val componentHolderDelegate = ComponentHolderDelegate<
		NotificationsFeatureApi,
		NotificationsFeatureDependencies,
		NotificationsComponent,
		> { dependencies ->
		DaggerNotificationsComponent.factory().create(
			dependencies.core(),
			dependencies.push(),
			dependencies.phone(),
			dependencies.router(),
		)
	}

	override var dependencyProvider: (() -> NotificationsFeatureDependencies)? by componentHolderDelegate::dependencyProvider

	override fun get(): NotificationsFeatureApi = componentHolderDelegate.get()

	fun clear() {
		componentHolderDelegate.clear()
	}
}