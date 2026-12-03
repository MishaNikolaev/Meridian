package com.nmichail.meridian.features.calls.conference.di

import androidx.lifecycle.ViewModel
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.calls.conference.data.api.ConferenceApi
import com.nmichail.meridian.features.calls.conference.data.api.createConferenceApi
import com.nmichail.meridian.features.calls.conference.data.repository.ConferenceRepositoryImpl
import com.nmichail.meridian.features.calls.conference.domain.repository.ConferenceRepository
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceViewModel
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap
import de.jensklingenberg.ktorfit.Ktorfit

@Module
abstract class ConferenceFeatureModule {
	companion object {
		@Provides
		@JvmStatic
		fun provideConferenceApi(ktorfit: Ktorfit): ConferenceApi = ktorfit.createConferenceApi()
	}

	@Binds
	abstract fun bindConferenceRepository(repository: ConferenceRepositoryImpl): ConferenceRepository

	@Binds
	@IntoMap
	@ViewModelKey(ConferenceViewModel::class)
	abstract fun bindConferenceViewModel(viewModel: ConferenceViewModel): ViewModel
}