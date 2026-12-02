package com.nmichail.meridian.features.calls.conference.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import com.nmichail.meridian.core.di.ComponentHolder
import com.nmichail.meridian.core.di.ComponentHolderDelegate
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceViewModel

object ConferenceComponentHolder : ComponentHolder<ConferenceFeatureApi, ConferenceFeatureDependencies> {

	private val componentHolderDelegate = ComponentHolderDelegate<
		ConferenceFeatureApi,
		ConferenceFeatureDependencies,
		ConferenceComponent,
		> { dependencies ->
		DaggerConferenceComponent.factory().create(
			dependencies.core(),
			dependencies.session(),
			dependencies.router(),
		)
	}

	override var dependencyProvider: (() -> ConferenceFeatureDependencies)? by componentHolderDelegate::dependencyProvider

	override fun get(): ConferenceFeatureApi = componentHolderDelegate.get()

	private val viewModels = ViewModelStore()

	fun conferenceViewModel(): ConferenceViewModel =
		ViewModelProvider.create(viewModels, get().viewModelFactory())[ConferenceViewModel::class]

	fun clear() {
		viewModels.clear()
		componentHolderDelegate.clear()
	}
}