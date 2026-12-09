package com.nmichail.meridian.features.contacts.di

import com.nmichail.meridian.core.di.FeatureApi
import com.nmichail.meridian.core.presentation.di.ViewModelFactory

interface ContactsFeatureApi : FeatureApi {

	fun viewModelFactory(): ViewModelFactory
}