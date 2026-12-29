package com.nmichail.meridian.di

import com.nmichail.meridian.features.dev.networkselection.presentation.NetworkSelectionRouter
import com.nmichail.meridian.navigation.router.networkselection.NetworkSelectionRouterImpl
import dagger.Binds
import dagger.Module

@Module
abstract class NetworkSelectionRoutersModule {

	@Binds
	abstract fun bindNetworkSelectionRouter(impl: NetworkSelectionRouterImpl): NetworkSelectionRouter
}