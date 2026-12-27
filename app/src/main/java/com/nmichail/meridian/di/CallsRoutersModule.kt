package com.nmichail.meridian.di

import com.nmichail.meridian.features.calls.catalog.presentation.CallsRouter
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceRouter
import com.nmichail.meridian.features.calls.personal.presentation.PersonalCallRouter
import com.nmichail.meridian.navigation.router.calls.CallsRouterImpl
import com.nmichail.meridian.navigation.router.calls.ConferenceRouterImpl
import dagger.Binds
import dagger.Module

@Module
abstract class CallsRoutersModule {

	@Binds
	abstract fun bindCallsRouter(impl: CallsRouterImpl): CallsRouter

	@Binds
	abstract fun bindPersonalCallRouter(impl: CallsRouterImpl): PersonalCallRouter

	@Binds
	abstract fun bindConferenceRouter(impl: ConferenceRouterImpl): ConferenceRouter
}