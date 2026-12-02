package com.nmichail.meridian.features.calls.personal.di

import androidx.lifecycle.ViewModel
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.calls.catalog.data.api.CallsApi
import com.nmichail.meridian.features.calls.catalog.data.api.createCallsApi
import com.nmichail.meridian.features.calls.catalog.data.repository.CallsRepositoryImpl
import com.nmichail.meridian.features.calls.catalog.domain.repository.CallsRepository
import com.nmichail.meridian.features.calls.personal.presentation.PersonalCallViewModel
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap
import de.jensklingenberg.ktorfit.Ktorfit

@Module
abstract class PersonalModule {

	companion object {

		@Provides
		@JvmStatic
		fun provideCallsApi(ktorfit: Ktorfit): CallsApi = ktorfit.createCallsApi()
	}

	@Binds
	abstract fun bindCallsRepository(repository: CallsRepositoryImpl): CallsRepository

	@Binds
	@IntoMap
	@ViewModelKey(PersonalCallViewModel::class)
	abstract fun bindPersonalCallViewModel(viewModel: PersonalCallViewModel): ViewModel
}