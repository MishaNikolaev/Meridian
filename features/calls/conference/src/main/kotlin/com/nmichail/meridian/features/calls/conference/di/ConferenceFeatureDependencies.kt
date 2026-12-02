package com.nmichail.meridian.features.calls.conference.di

import com.nmichail.meridian.core.di.BaseDependencyHolder
import com.nmichail.meridian.core.di.DependencyHolder0
import com.nmichail.meridian.core.di.FeatureDependencies
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceRouter
import com.nmichail.meridian.shared.chat.di.ChatSessionApi

interface ConferenceFeatureDependencies : FeatureDependencies {

	fun core(): CoreApi

	fun session(): ChatSessionApi

	fun router(): ConferenceRouter
}

fun conferenceFeatureDependencies(
	core: CoreApi,
	session: ChatSessionApi,
	router: ConferenceRouter,
): ConferenceFeatureDependencies =
	object : DependencyHolder0<ConferenceFeatureDependencies>() {
		override val block: (BaseDependencyHolder<ConferenceFeatureDependencies>) -> ConferenceFeatureDependencies = { holder ->
			object : ConferenceFeatureDependencies {
				override fun core(): CoreApi = core

				override fun session(): ChatSessionApi = session

				override fun router(): ConferenceRouter = router

				override val dependencyHolder: BaseDependencyHolder<out FeatureDependencies> = holder
			}
		}
	}.dependencies