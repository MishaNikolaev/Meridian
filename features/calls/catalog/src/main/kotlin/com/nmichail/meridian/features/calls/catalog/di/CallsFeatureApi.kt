package com.nmichail.meridian.features.calls.catalog.di

import com.nmichail.meridian.core.di.FeatureApi
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.presentation.di.ViewModelFactory
import com.nmichail.meridian.features.calls.catalog.domain.usecase.LoadCallIceUseCase
import com.nmichail.meridian.features.calls.catalog.presentation.CallsRouter

interface CallsFeatureApi : FeatureApi {

	fun viewModelFactory(): ViewModelFactory

	fun core(): CoreApi

	fun loadCallIceUseCase(): LoadCallIceUseCase

	fun errorDelegate(): ErrorDelegate

	fun router(): CallsRouter
}