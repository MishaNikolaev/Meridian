package com.nmichail.meridian.features.notifications.di

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.notifications.presentation.NotificationsViewModel
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap

@Module
abstract class NotificationsFeatureModule {

	companion object {

		@Provides
		@JvmStatic
		fun provideStoreFactory(): StoreFactory = DefaultStoreFactory()
	}

	@Binds
	@IntoMap
	@ViewModelKey(NotificationsViewModel::class)
	abstract fun bindNotificationsViewModel(viewModel: NotificationsViewModel): ViewModel
}
