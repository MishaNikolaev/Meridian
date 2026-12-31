package com.nmichail.meridian.features.dev.networkselection.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NetworkSelectionViewModel @Inject constructor(
	storeFactory: NetworkSelectionStoreFactory,
	private val router: NetworkSelectionRouter,
) : MeridianViewModel() {

	override val store = storeFactory.create()

	val state: StateFlow<NetworkSelectionStore.State> = store.stateFlow(viewModelScope)

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					is NetworkSelectionStore.Label.NavigateBack -> router.navigateBack()
					is NetworkSelectionStore.Label.RestartApp   -> router.restartApp()
				}
			}
		}
	}

	fun accept(intent: NetworkSelectionStore.Intent) {
		store.accept(intent)
	}
}
