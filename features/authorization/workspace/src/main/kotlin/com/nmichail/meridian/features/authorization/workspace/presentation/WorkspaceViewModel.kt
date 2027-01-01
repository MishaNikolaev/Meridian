package com.nmichail.meridian.features.authorization.workspace.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WorkspaceViewModel @Inject constructor(
	storeFactory: WorkspaceStoreFactory,
	private val router: WorkspaceRouter,
) : MeridianViewModel() {

	override val store = storeFactory.create()

	val state: StateFlow<WorkspaceStore.State> = store.stateFlow(viewModelScope)

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					WorkspaceStore.Label.NavigateToHome             -> router.navigateToHome()
					WorkspaceStore.Label.NavigateToSignIn           -> router.navigateToSignIn()
					WorkspaceStore.Label.NavigateToNetworkSelection -> router.navigateToNetworkSelection()
					WorkspaceStore.Label.NavigateBack               -> router.navigateBack()
				}
			}
		}
	}

	fun accept(intent: WorkspaceStore.Intent) {
		store.accept(intent)
	}
}