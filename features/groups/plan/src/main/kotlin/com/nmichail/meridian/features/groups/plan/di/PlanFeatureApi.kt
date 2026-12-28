package com.nmichail.meridian.features.groups.plan.di

import com.nmichail.meridian.core.di.FeatureApi
import com.nmichail.meridian.core.presentation.di.ViewModelFactory

interface PlanFeatureApi : FeatureApi {

	fun viewModelFactory(): ViewModelFactory
}