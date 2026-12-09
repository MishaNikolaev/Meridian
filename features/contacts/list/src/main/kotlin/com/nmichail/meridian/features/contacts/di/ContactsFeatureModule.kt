package com.nmichail.meridian.features.contacts.di

import androidx.lifecycle.ViewModel
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.contacts.data.datasource.ContactLocalDataSource
import com.nmichail.meridian.features.contacts.data.datasource.ContactLocalDataSourceImpl
import com.nmichail.meridian.features.contacts.data.repository.ContactRepositoryImpl
import com.nmichail.meridian.features.contacts.domain.repository.ContactRepository
import com.nmichail.meridian.features.contacts.presentation.ContactsViewModel
import com.nmichail.meridian.shared.organization.di.OrganizationModule
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module(includes = [OrganizationModule::class])
abstract class ContactsFeatureModule {

	@Binds
	abstract fun bindContactLocalDataSource(impl: ContactLocalDataSourceImpl): ContactLocalDataSource

	@Binds
	abstract fun bindContactRepository(impl: ContactRepositoryImpl): ContactRepository

	@Binds
	@IntoMap
	@ViewModelKey(ContactsViewModel::class)
	abstract fun bindContactsViewModel(viewModel: ContactsViewModel): ViewModel
}