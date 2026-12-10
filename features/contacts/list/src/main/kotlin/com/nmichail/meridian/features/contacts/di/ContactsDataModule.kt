package com.nmichail.meridian.features.contacts.di

import com.nmichail.meridian.features.contacts.data.datasource.ContactLocalDataSource
import com.nmichail.meridian.features.contacts.data.datasource.ContactLocalDataSourceImpl
import com.nmichail.meridian.features.contacts.data.repository.ContactRepositoryImpl
import com.nmichail.meridian.features.contacts.domain.repository.ContactRepository
import dagger.Binds
import dagger.Module

@Module
abstract class ContactsDataModule {

	@Binds
	abstract fun bindContactLocalDataSource(impl: ContactLocalDataSourceImpl): ContactLocalDataSource

	@Binds
	abstract fun bindContactRepository(impl: ContactRepositoryImpl): ContactRepository
}