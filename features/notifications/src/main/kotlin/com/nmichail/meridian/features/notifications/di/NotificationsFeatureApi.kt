package com.nmichail.meridian.features.notifications.di

import com.nmichail.meridian.core.di.FeatureApi
import com.nmichail.meridian.core.presentation.di.ViewModelFactory

interface NotificationsFeatureApi : FeatureApi {

	fun viewModelFactory(): ViewModelFactory
}