package com.nmichail.meridian.features.bots.di

import androidx.lifecycle.ViewModel
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.bots.presentation.BotCardViewModel
import com.nmichail.meridian.features.bots.presentation.BotChatViewModel
import com.nmichail.meridian.shared.bots.di.BotsModule as BotsDataModule
import com.nmichail.meridian.shared.bots.recordings.di.RecordingsModule
import com.nmichail.meridian.shared.organization.di.OrganizationModule
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module(includes = [BotsDataModule::class, RecordingsModule::class, OrganizationModule::class])
abstract class BotsModule {

	@Binds
	@IntoMap
	@ViewModelKey(BotCardViewModel::class)
	abstract fun bindBotCardViewModel(viewModel: BotCardViewModel): ViewModel

	@Binds
	@IntoMap
	@ViewModelKey(BotChatViewModel::class)
	abstract fun bindBotChatViewModel(viewModel: BotChatViewModel): ViewModel
}