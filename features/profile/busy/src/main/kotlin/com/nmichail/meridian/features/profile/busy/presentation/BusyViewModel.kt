package com.nmichail.meridian.features.profile.busy.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BusyViewModel @Inject constructor(
	storeFactory: BusyStoreFactory,
	private val router: BusyRouter,
) : MeridianViewModel() {

	private val store = storeFactory.create()

	val state: StateFlow<BusyStore.State> = store.stateFlow(viewModelScope)

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					BusyStore.Label.NavigateBack -> router.navigateBack()
				}
			}
		}
	}

	fun accept(intent: BusyStore.Intent) {
		store.accept(intent)
	}

	override fun onCleared() {
		store.dispose()
		super.onCleared()
	}
}