package com.nmichail.meridian.features.bots.botcard.di

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.bots.botcard.presentation.BotCardViewModel
import com.nmichail.meridian.shared.bots.di.BotsModule as BotsDataModule
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap

@Module(includes = [BotsDataModule::class])
abstract class BotCardFeatureModule {

	companion object {

		@Provides
		@JvmStatic
		fun provideStoreFactory(): StoreFactory = DefaultStoreFactory()
	}

	@Binds
	@IntoMap
	@ViewModelKey(BotCardViewModel::class)
	abstract fun bindBotCardViewModel(viewModel: BotCardViewModel): ViewModel
}
