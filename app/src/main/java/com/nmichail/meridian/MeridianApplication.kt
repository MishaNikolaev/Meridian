package com.nmichail.meridian

import android.app.Application
import coil3.SingletonImageLoader
import com.nmichail.meridian.component.ui.theme.loadTheme
import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.di.AppComponent
import com.nmichail.meridian.di.DaggerAppComponent
import com.nmichail.meridian.di.FeatureComponents
import javax.inject.Inject

class MeridianApplication : Application() {
	lateinit var component: AppComponent
		private set

	@Inject
	lateinit var networkConfig: NetworkConfig

	@Inject
	lateinit var featureComponents: FeatureComponents

	override fun onCreate() {
		super.onCreate()

		component = DaggerAppComponent.factory().create(this)
		component.inject(this)
		SingletonImageLoader.setSafe { component.imageLoader() }
		loadTheme(this)
		featureComponents.install(component)
		openSignedInSession()
		check(networkConfig.baseUrl.isNotBlank())
	}

	private fun openSignedInSession() {
		val session = component.sessionRepository()
		if (session.isSignedIn() || !session.getAccessToken().isNullOrBlank()) {
			featureComponents.openSession()
		}
	}
}
