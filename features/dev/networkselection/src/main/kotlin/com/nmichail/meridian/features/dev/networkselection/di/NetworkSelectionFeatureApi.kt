package com.nmichail.meridian.features.dev.networkselection.di

import com.nmichail.meridian.core.di.FeatureApi
import com.nmichail.meridian.core.presentation.di.ViewModelFactory

interface NetworkSelectionFeatureApi : FeatureApi {

	fun viewModelFactory(): ViewModelFactory
}