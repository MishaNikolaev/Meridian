package com.nmichail.meridian.features.contacts.unregistered.di

import androidx.lifecycle.ViewModel
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.contacts.unregistered.presentation.UnregisteredAccountViewModel
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module
abstract class UnregisteredAccountFeatureModule {

	@Binds
	@IntoMap
	@ViewModelKey(UnregisteredAccountViewModel::class)
	abstract fun bindUnregisteredAccountViewModel(viewModel: UnregisteredAccountViewModel): ViewModel
}