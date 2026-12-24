package com.nmichail.meridian.shared.bots.di

import com.nmichail.meridian.core.di.PerFeature
import com.nmichail.meridian.shared.bots.data.api.BotApi
import com.nmichail.meridian.shared.bots.data.api.createBotApi
import com.nmichail.meridian.shared.bots.data.datasource.BotMessageDataSource
import com.nmichail.meridian.shared.bots.data.datasource.BotMessageDataSourceImpl
import com.nmichail.meridian.shared.bots.data.repository.BotRepositoryImpl
import com.nmichail.meridian.shared.bots.domain.repository.BotRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import de.jensklingenberg.ktorfit.Ktorfit

@Module
abstract class BotsModule {

	companion object {

		@Provides
		@PerFeature
		@JvmStatic
		fun provideBotApi(ktorfit: Ktorfit): BotApi = ktorfit.createBotApi()
	}

	@Binds
	abstract fun bindBotMessageDataSource(impl: BotMessageDataSourceImpl): BotMessageDataSource

	@Binds
	abstract fun bindBotRepository(impl: BotRepositoryImpl): BotRepository
}