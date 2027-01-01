package com.nmichail.meridian.features.authorization.splash.di

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.authorization.splash.presentation.SplashViewModel
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap

@Module
abstract class SplashModule {

	companion object {

		@Provides
		@JvmStatic
		fun provideStoreFactory(): StoreFactory = DefaultStoreFactory()
	}

	@Binds
	@IntoMap
	@ViewModelKey(SplashViewModel::class)
	abstract fun bindSplashViewModel(viewModel: SplashViewModel): ViewModel
}
