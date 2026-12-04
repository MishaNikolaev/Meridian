package com.nmichail.meridian.features.calls.catalog.di

import androidx.lifecycle.ViewModel
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.calls.catalog.data.api.CallsApi
import com.nmichail.meridian.features.calls.catalog.data.api.createCallsApi
import com.nmichail.meridian.features.calls.catalog.data.repository.CallsRepositoryImpl
import com.nmichail.meridian.features.calls.catalog.domain.repository.CallsRepository
import com.nmichail.meridian.shared.calls.data.repository.ConferencesRepositoryImpl
import com.nmichail.meridian.shared.calls.domain.repository.ConferencesRepository
import com.nmichail.meridian.features.calls.catalog.presentation.CallsViewModel
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap
import de.jensklingenberg.ktorfit.Ktorfit

@Module
abstract class CallsFeatureModule {
	companion object {
		@Provides
		@JvmStatic
		fun provideCallsApi(ktorfit: Ktorfit): CallsApi = ktorfit.createCallsApi()
	}

	@Binds
	abstract fun bindCallsRepository(repository: CallsRepositoryImpl): CallsRepository

	@Binds
	abstract fun bindConferencesRepository(repository: ConferencesRepositoryImpl): ConferencesRepository

	@Binds
	@IntoMap
	@ViewModelKey(CallsViewModel::class)
	abstract fun bindCallsViewModel(viewModel: CallsViewModel): ViewModel
}