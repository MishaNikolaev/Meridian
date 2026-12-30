package com.nmichail.meridian.features.profile.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel @Inject constructor(
	storeFactory: ProfileStoreFactory,
	private val router: ProfileRouter,
) : MeridianViewModel() {

	private val store = storeFactory.create()

	val state: StateFlow<ProfileStore.State> = store.stateFlow(viewModelScope)

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					is ProfileStore.Label.NavigateToAbout            -> router.navigateToAbout()
					is ProfileStore.Label.NavigateToBusy             -> router.navigateToBusy()
					is ProfileStore.Label.NavigateToNetworkSelection -> router.navigateToNetworkSelection()
					is ProfileStore.Label.NavigateToPerson           -> router.navigateToPerson(label.userId)
					is ProfileStore.Label.NavigateToWorkspace        -> router.navigateToWorkspace()
				}
			}
		}
	}

	fun accept(intent: ProfileStore.Intent) {
		store.accept(intent)
	}

	override fun onCleared() {
		store.dispose()
		super.onCleared()
	}
}