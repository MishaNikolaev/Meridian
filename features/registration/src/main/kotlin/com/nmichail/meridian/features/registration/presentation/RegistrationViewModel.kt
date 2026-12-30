package com.nmichail.meridian.features.registration.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RegistrationViewModel @Inject constructor(
	storeFactory: RegistrationStoreFactory,
	private val router: RegistrationRouter,
) : MeridianViewModel() {

	override val store = storeFactory.create()

	val state: StateFlow<RegistrationStore.State> = store.stateFlow(viewModelScope)

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					RegistrationStore.Label.NavigateToHome      -> router.navigateToHome()
					RegistrationStore.Label.NavigateToSignIn    -> router.navigateToSignIn()
					RegistrationStore.Label.NavigateToWorkspace -> router.navigateToWorkspace()
					RegistrationStore.Label.NavigateBack        -> router.navigateBack()
				}
			}
		}
	}

	fun accept(intent: RegistrationStore.Intent) {
		store.accept(intent)
	}
}