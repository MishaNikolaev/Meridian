package com.nmichail.meridian.features.calls.catalog.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import com.nmichail.meridian.features.calls.catalog.presentation.CallsViewModel
import com.nmichail.meridian.core.di.ComponentHolder
import com.nmichail.meridian.core.di.ComponentHolderDelegate

object CallsComponentHolder : ComponentHolder<CallsFeatureApi, CallsFeatureDependencies> {

	private val componentHolderDelegate = ComponentHolderDelegate<
		CallsFeatureApi,
		CallsFeatureDependencies,
		CallsComponent,
		> { dependencies ->
		DaggerCallsComponent.factory().create(
			dependencies.core(),
			dependencies.session(),
			dependencies.phone(),
			dependencies.signal(),
			dependencies.router(),
		)
	}

	override var dependencyProvider: (() -> CallsFeatureDependencies)? by componentHolderDelegate::dependencyProvider

	override fun get(): CallsFeatureApi = componentHolderDelegate.get()

	private val viewModels = ViewModelStore()

	fun callsViewModel(): CallsViewModel =
		ViewModelProvider.create(viewModels, get().viewModelFactory())[CallsViewModel::class]

	fun clear() {
		viewModels.clear()
		componentHolderDelegate.clear()
	}
}