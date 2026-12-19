package com.nmichail.meridian.features.notifications.di

import androidx.lifecycle.ViewModel
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.notifications.presentation.NotificationsViewModel
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module
abstract class NotificationsFeatureModule {

	@Binds
	@IntoMap
	@ViewModelKey(NotificationsViewModel::class)
	abstract fun bindNotificationsViewModel(viewModel: NotificationsViewModel): ViewModel
}