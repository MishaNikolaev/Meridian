package com.nmichail.meridian.features.calls.personal.di

import androidx.lifecycle.ViewModel
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.calls.personal.presentation.PersonalCallViewModel
import com.nmichail.meridian.shared.calls.di.CallIceModule
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module(includes = [CallIceModule::class])
abstract class PersonalModule {

	@Binds
	@IntoMap
	@ViewModelKey(PersonalCallViewModel::class)
	abstract fun bindPersonalCallViewModel(viewModel: PersonalCallViewModel): ViewModel
}
