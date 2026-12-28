package com.nmichail.meridian.features.calls.personal.di

import com.nmichail.meridian.core.di.BaseDependencyHolder
import com.nmichail.meridian.core.di.DependencyHolder0
import com.nmichail.meridian.core.di.FeatureDependencies
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.features.calls.personal.presentation.PersonalCallRouter
import com.nmichail.meridian.shared.calls.di.PhoneSessionApi
import com.nmichail.meridian.shared.chat.di.ChatRealtimeComponent
import com.nmichail.meridian.shared.chat.di.ChatSessionApi
import com.nmichail.meridian.shared.signal.di.SignalSessionApi

interface PersonalFeatureDependencies : FeatureDependencies {

	fun core(): CoreApi

	fun realtime(): ChatRealtimeComponent

	fun session(): ChatSessionApi

	fun phone(): PhoneSessionApi

	fun signal(): SignalSessionApi

	fun router(): PersonalCallRouter
}

fun personalFeatureDependencies(
	core: CoreApi,
	realtime: ChatRealtimeComponent,
	session: ChatSessionApi,
	phone: PhoneSessionApi,
	signal: SignalSessionApi,
	router: PersonalCallRouter,
): PersonalFeatureDependencies = object : DependencyHolder0<PersonalFeatureDependencies>() {
	override val block: (BaseDependencyHolder<PersonalFeatureDependencies>) -> PersonalFeatureDependencies =
		{ holder ->
			object : PersonalFeatureDependencies {
				override fun core(): CoreApi = core

				override fun realtime(): ChatRealtimeComponent = realtime

				override fun session(): ChatSessionApi = session

				override fun phone(): PhoneSessionApi = phone

				override fun signal(): SignalSessionApi = signal

				override fun router(): PersonalCallRouter = router

				override val dependencyHolder: BaseDependencyHolder<out FeatureDependencies> = holder
			}
		}
}.dependencies
