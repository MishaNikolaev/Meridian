package com.nmichail.meridian.features.contacts.di

import androidx.lifecycle.ViewModel
import com.nmichail.meridian.component.photopicker.di.PhotoModule
import com.nmichail.meridian.core.presentation.di.ViewModelKey
import com.nmichail.meridian.features.contacts.presentation.ContactsViewModel
import com.nmichail.meridian.shared.contacts.di.ContactsDataModule
import com.nmichail.meridian.shared.organization.di.OrganizationModule
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module(includes = [ContactsDataModule::class, OrganizationModule::class, PhotoModule::class])
abstract class ContactsFeatureModule {

	@Binds
	@IntoMap
	@ViewModelKey(ContactsViewModel::class)
	abstract fun bindContactsViewModel(viewModel: ContactsViewModel): ViewModel
}