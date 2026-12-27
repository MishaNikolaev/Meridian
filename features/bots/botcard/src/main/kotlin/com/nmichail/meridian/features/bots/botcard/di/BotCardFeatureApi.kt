package com.nmichail.meridian.features.bots.botcard.di

import com.nmichail.meridian.core.di.FeatureApi
import com.nmichail.meridian.core.presentation.di.ViewModelFactory

interface BotCardFeatureApi : FeatureApi {

	fun viewModelFactory(): ViewModelFactory
}