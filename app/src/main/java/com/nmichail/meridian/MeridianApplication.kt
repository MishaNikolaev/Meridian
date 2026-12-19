package com.nmichail.meridian

import android.app.Application
import androidx.work.Configuration
import coil3.SingletonImageLoader
import com.nmichail.meridian.component.ui.theme.loadTheme
import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.core.network.session.SessionListener
import com.nmichail.meridian.di.AppComponent
import com.nmichail.meridian.di.DaggerAppComponent
import com.nmichail.meridian.di.FeatureComponents
import com.nmichail.meridian.shared.push.worker.PushWorkerFactory
import javax.inject.Inject

class MeridianApplication : Application(), Configuration.Provider {
	lateinit var component: AppComponent
		private set

	@Inject
	lateinit var networkConfig: NetworkConfig

	@Inject
	lateinit var featureComponents: FeatureComponents

	@Inject
	lateinit var sessionListener: SessionListener

	@Inject
	lateinit var pushWorkerFactory: PushWorkerFactory

	override fun onCreate() {
		super.onCreate()

		component = DaggerAppComponent.factory().create(this)
		component.inject(this)
		SingletonImageLoader.setSafe { component.imageLoader() }
		loadTheme(this)
		featureComponents.install(core = component, push = component)
		openSignedInSession()
		check(networkConfig.baseUrl.isNotBlank())
	}

	override val workManagerConfiguration: Configuration
		get() = Configuration.Builder()
			.setWorkerFactory(pushWorkerFactory)
			.build()

	private fun openSignedInSession() {
		val session = component.sessionRepository()
		if (session.isSignedIn() || !session.getAccessToken().isNullOrBlank()) {
			sessionListener.opened()
		}
	}
}
