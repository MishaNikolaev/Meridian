package com.nmichail.meridian.features.dev.networkselection.di

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.dev.networkselection.data.repository.EndpointRepositoryImpl
import com.nmichail.meridian.features.dev.networkselection.data.repository.MockRepositoryImpl
import com.nmichail.meridian.features.dev.networkselection.domain.repository.EndpointRepository
import com.nmichail.meridian.features.dev.networkselection.domain.repository.MockRepository
import com.nmichail.meridian.features.dev.networkselection.presentation.NetworkSelectionViewModel
import com.nmichail.meridian.shared.session.di.AuthorizationModule
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap

@Module(includes = [AuthorizationModule::class])
abstract class NetworkSelectionModule {

	companion object {

		@Provides
		@JvmStatic
		fun provideStoreFactory(): StoreFactory = DefaultStoreFactory()
	}

	@Binds
	abstract fun bindEndpointRepository(impl: EndpointRepositoryImpl): EndpointRepository

	@Binds
	abstract fun bindMockRepository(impl: MockRepositoryImpl): MockRepository

	@Binds
	@IntoMap
	@ViewModelKey(NetworkSelectionViewModel::class)
	abstract fun bindNetworkSelectionViewModel(viewModel: NetworkSelectionViewModel): ViewModel
}
