package com.nmichail.meridian.features.calls.personal.di

import com.nmichail.meridian.core.di.FeatureApi
import com.nmichail.meridian.core.presentation.di.ViewModelFactory

interface PersonalFeatureApi : FeatureApi {

	fun viewModelFactory(): ViewModelFactory
}