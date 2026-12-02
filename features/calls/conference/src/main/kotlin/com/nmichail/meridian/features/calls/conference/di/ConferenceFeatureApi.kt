package com.nmichail.meridian.features.calls.conference.di

import com.nmichail.meridian.core.di.FeatureApi
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.presentation.di.ViewModelFactory
import com.nmichail.meridian.features.calls.conference.domain.usecase.JoinConferenceUseCase

interface ConferenceFeatureApi : FeatureApi {

	fun viewModelFactory(): ViewModelFactory

	fun joinConferenceUseCase(): JoinConferenceUseCase

	fun errorDelegate(): ErrorDelegate
}