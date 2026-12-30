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
import com.nmichail.meridian.features.push.di.PushFeatureApi
import com.nmichail.meridian.features.push.di.PushFeatureHost
import com.nmichail.meridian.features.push.presentation.ui.PushChannelsInitializer
import com.nmichail.meridian.shared.push.worker.PushWorkerFactory
import dagger.Lazy
import javax.inject.Inject

class MeridianApplication : Application(), Configuration.Provider, PushFeatureHost {
	lateinit var component: AppComponent
		private set

	val networkConfig: NetworkConfig
		get() = component.networkConfig()

	@Inject
	lateinit var featureComponents: FeatureComponents

	@Inject
	lateinit var sessionListener: SessionListener

	@Inject
	lateinit var pushChannelsInitializer: PushChannelsInitializer

	@Inject
	lateinit var pushWorkerFactory: Lazy<PushWorkerFactory>

	override fun onCreate() {
		super.onCreate()

		component = DaggerAppComponent.factory().create(this)
		component.inject(this)
		SingletonImageLoader.setSafe { component.imageLoader() }
		loadTheme(this)
		featureComponents.install(core = component, push = component)
		pushChannelsInitializer.createChannels()
		openSignedInSession()
	}

	override val workManagerConfiguration: Configuration
		get() = Configuration.Builder()
			.setWorkerFactory(pushWorkerFactory.get())
			.build()

	override fun pushFeatureApi(): PushFeatureApi = component

	private fun openSignedInSession() {
		val session = component.sessionRepository()
		if (session.isSignedIn() || !session.getAccessToken().isNullOrBlank()) {
			sessionListener.opened()
		}
	}
}
