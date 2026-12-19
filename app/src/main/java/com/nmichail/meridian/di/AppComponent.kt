package com.nmichail.meridian.di

import android.content.Context
import coil3.ImageLoader
import com.nmichail.meridian.MeridianApplication
import com.nmichail.meridian.component.photopicker.di.PhotoLoaderModule
import com.nmichail.meridian.component.photopicker.di.PhotoLocalModule
import com.nmichail.meridian.core.navigation.di.NavigationModule
import com.nmichail.meridian.core.navigation.router.GlobalRouter
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.core.network.di.NetworkModule
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.core.network.session.SessionListener
import com.nmichail.meridian.features.push.di.PushFeatureApi
import com.nmichail.meridian.features.push.di.PushFeatureModule
import com.nmichail.meridian.shared.push.di.PushApi
import com.nmichail.meridian.shared.push.di.PushDataModule
import com.nmichail.meridian.shared.session.di.SessionDataModule
import dagger.Binds
import dagger.BindsInstance
import dagger.Component
import dagger.Module
import javax.inject.Singleton

@Module(subcomponents = [ActivityComponent::class])
interface AppModule {

	@Binds
	@Singleton
	fun bindSessionListener(impl: AppSessionListener): SessionListener
}

@Singleton
@Component(
	modules = [
		AppModule::class,
		PhotoLoaderModule::class,
		PhotoLocalModule::class,
		NavigationModule::class,
		NetworkModule::class,
		RoutersModule::class,
		SessionDataModule::class,
		PushDataModule::class,
		PushFeatureModule::class,
	],
)
interface AppComponent : CoreApi, PushApi, PushFeatureApi {

	fun imageLoader(): ImageLoader

	fun globalRouter(): GlobalRouter

	fun inject(application: MeridianApplication)

	fun activityComponent(): ActivityComponent.Factory

	@Component.Factory
	interface Factory {

		fun create(@BindsInstance @ApplicationContext context: Context): AppComponent
	}
}
