package com.nmichail.meridian.features.bots.botcard.di

import androidx.lifecycle.ViewModel
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.bots.botcard.presentation.BotCardViewModel
import com.nmichail.meridian.shared.bots.di.BotsModule as BotsDataModule
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module(includes = [BotsDataModule::class])
abstract class BotCardFeatureModule {

	@Binds
	@IntoMap
	@ViewModelKey(BotCardViewModel::class)
	abstract fun bindBotCardViewModel(viewModel: BotCardViewModel): ViewModel
}