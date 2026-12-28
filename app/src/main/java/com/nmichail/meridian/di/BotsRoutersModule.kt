package com.nmichail.meridian.di

import com.nmichail.meridian.features.bots.botcard.presentation.BotCardRouter
import com.nmichail.meridian.features.bots.presentation.BotsRouter
import com.nmichail.meridian.navigation.router.bots.BotsRouterImpl
import dagger.Binds
import dagger.Module

@Module
abstract class BotsRoutersModule {

	@Binds
	abstract fun bindBotsRouter(impl: BotsRouterImpl): BotsRouter

	@Binds
	abstract fun bindBotCardRouter(impl: BotsRouterImpl): BotCardRouter
}