package com.nmichail.meridian.features.groups.info.di

import androidx.lifecycle.ViewModel
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import com.nmichail.meridian.component.photopicker.di.PhotoModule
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.groups.info.data.GroupLinkRepositoryImpl
import com.nmichail.meridian.features.groups.info.domain.repository.GroupLinkRepository
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoViewModel
import com.nmichail.meridian.shared.bots.atlassian.di.AtlassianModule
import com.nmichail.meridian.shared.organization.di.OrganizationModule
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.multibindings.IntoMap

@Module(includes = [PhotoModule::class, OrganizationModule::class, AtlassianModule::class])
abstract class GroupInfoFeatureModule {

	companion object {

		@Provides
		@JvmStatic
		fun provideStoreFactory(): StoreFactory = DefaultStoreFactory()
	}

	@Binds
	abstract fun bindGroupLinkRepository(repository: GroupLinkRepositoryImpl): GroupLinkRepository

	@Binds
	@IntoMap
	@ViewModelKey(GroupInfoViewModel::class)
	abstract fun bindGroupInfoViewModel(viewModel: GroupInfoViewModel): ViewModel
}
