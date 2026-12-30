package com.nmichail.meridian.features.profile.busy.di

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.profile.busy.presentation.BusyViewModel
import com.nmichail.meridian.shared.busy.di.BusyModule as BusyDataModule
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap

@Module(includes = [BusyDataModule::class])
abstract class BusyModule {

	companion object {

		@Provides
		@JvmStatic
		fun provideStoreFactory(): StoreFactory = DefaultStoreFactory()
	}

	@Binds
	@IntoMap
	@ViewModelKey(BusyViewModel::class)
	abstract fun bindBusyViewModel(viewModel: BusyViewModel): ViewModel
}