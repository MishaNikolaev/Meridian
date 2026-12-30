package com.nmichail.meridian.features.profile.about.di

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.profile.about.presentation.AboutViewModel
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap

@Module
abstract class AboutModule {

	companion object {

		@Provides
		@JvmStatic
		fun provideStoreFactory(): StoreFactory = DefaultStoreFactory()
	}

	@Binds
	@IntoMap
	@ViewModelKey(AboutViewModel::class)
	abstract fun bindAboutViewModel(viewModel: AboutViewModel): ViewModel
}