package com.nmichail.meridian.di

import com.nmichail.meridian.core.network.session.SessionListener
import com.nmichail.meridian.shared.push.domain.scenario.RegisterPushTokenScenario
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Singleton
class AppSessionListener @Inject constructor(
	private val features: FeatureComponents,
	private val registerPushTokenScenario: Lazy<RegisterPushTokenScenario>,
) : SessionListener {

	private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

	override fun opened() {
		features.openSession()
		scope.launch {
			registerPushTokenScenario.get()()
		}
	}

	override fun cleared() {
		features.closeSession()
	}
}