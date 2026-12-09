package com.nmichail.meridian.features.contacts.di

import com.nmichail.meridian.core.di.BaseDependencyHolder
import com.nmichail.meridian.core.di.DependencyHolder0
import com.nmichail.meridian.core.di.FeatureDependencies
import com.nmichail.meridian.core.network.di.CoreApi
import com.nmichail.meridian.features.contacts.presentation.ContactsRouter
import com.nmichail.meridian.shared.chat.di.ChatSessionApi

interface ContactsFeatureDependencies : FeatureDependencies {

	fun core(): CoreApi

	fun session(): ChatSessionApi

	fun router(): ContactsRouter
}

fun contactsFeatureDependencies(
	core: CoreApi,
	session: ChatSessionApi,
	router: ContactsRouter,
): ContactsFeatureDependencies = object : DependencyHolder0<ContactsFeatureDependencies>() {
	override val block: (BaseDependencyHolder<ContactsFeatureDependencies>) -> ContactsFeatureDependencies = { holder ->
		object : ContactsFeatureDependencies {
			override fun core(): CoreApi = core

			override fun session(): ChatSessionApi = session

			override fun router(): ContactsRouter = router

			override val dependencyHolder: BaseDependencyHolder<out FeatureDependencies> = holder
		}
	}
}.dependencies