package com.nmichail.meridian.features.contacts.di

import com.nmichail.meridian.core.di.ComponentHolder
import com.nmichail.meridian.core.di.ComponentHolderDelegate

object ContactsComponentHolder : ComponentHolder<ContactsFeatureApi, ContactsFeatureDependencies> {

	private val componentHolderDelegate = ComponentHolderDelegate<
		ContactsFeatureApi,
		ContactsFeatureDependencies,
		ContactsComponent,
		> { dependencies ->
		DaggerContactsComponent.factory().create(
			dependencies.core(),
			dependencies.session(),
			dependencies.router(),
		)
	}

	override var dependencyProvider: (() -> ContactsFeatureDependencies)? by componentHolderDelegate::dependencyProvider

	override fun get(): ContactsFeatureApi = componentHolderDelegate.get()

	fun clear() {
		componentHolderDelegate.clear()
	}
}