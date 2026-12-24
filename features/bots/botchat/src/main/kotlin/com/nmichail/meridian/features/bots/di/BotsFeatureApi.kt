package com.nmichail.meridian.features.bots.di

import com.nmichail.meridian.core.di.FeatureApi
import com.nmichail.meridian.core.presentation.di.ViewModelFactory

interface BotsFeatureApi : FeatureApi {

	fun viewModelFactory(): ViewModelFactory
}