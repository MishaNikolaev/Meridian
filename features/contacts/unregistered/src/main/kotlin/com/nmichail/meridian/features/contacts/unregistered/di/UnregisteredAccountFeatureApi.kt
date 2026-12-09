package com.nmichail.meridian.features.contacts.unregistered.di

import com.nmichail.meridian.core.di.FeatureApi
import com.nmichail.meridian.core.presentation.di.ViewModelFactory

interface UnregisteredAccountFeatureApi : FeatureApi {

	fun viewModelFactory(): ViewModelFactory
}