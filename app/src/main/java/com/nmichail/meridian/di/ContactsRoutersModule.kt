package com.nmichail.meridian.di

import com.nmichail.meridian.features.contacts.presentation.ContactsRouter
import com.nmichail.meridian.features.contacts.unregistered.presentation.UnregisteredAccountRouter
import com.nmichail.meridian.navigation.router.contacts.ContactsRouterImpl
import dagger.Binds
import dagger.Module

@Module
abstract class ContactsRoutersModule {

	@Binds
	abstract fun bindContactsRouter(impl: ContactsRouterImpl): ContactsRouter

	@Binds
	abstract fun bindUnregisteredAccountRouter(impl: ContactsRouterImpl): UnregisteredAccountRouter
}