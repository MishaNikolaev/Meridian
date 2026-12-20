package com.nmichail.meridian.features.notifications.di

import com.nmichail.meridian.core.di.BaseDependencyHolder
import com.nmichail.meridian.core.di.DependencyHolder0
import com.nmichail.meridian.core.di.FeatureDependencies
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.features.notifications.presentation.NotificationsRouter
import com.nmichail.meridian.shared.calls.di.PhoneSessionApi
import com.nmichail.meridian.shared.push.di.PushApi

interface NotificationsFeatureDependencies : FeatureDependencies {

	fun core(): CoreApi

	fun push(): PushApi

	fun phone(): PhoneSessionApi

	fun router(): NotificationsRouter
}

fun notificationsFeatureDependencies(
	core: CoreApi,
	push: PushApi,
	phone: PhoneSessionApi,
	router: NotificationsRouter,
): NotificationsFeatureDependencies = object : DependencyHolder0<NotificationsFeatureDependencies>() {
	override val block: (BaseDependencyHolder<NotificationsFeatureDependencies>) -> NotificationsFeatureDependencies =
		{ holder ->
			object : NotificationsFeatureDependencies {
				override fun core(): CoreApi = core

				override fun push(): PushApi = push

				override fun phone(): PhoneSessionApi = phone

				override fun router(): NotificationsRouter = router

				override val dependencyHolder: BaseDependencyHolder<out FeatureDependencies> = holder
			}
		}
}.dependencies