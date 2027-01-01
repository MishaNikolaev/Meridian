package com.nmichail.meridian.features.authorization.signin.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SignInViewModel @Inject constructor(
	storeFactory: SignInStoreFactory,
	private val router: SignInRouter,
) : MeridianViewModel() {

	override val store = storeFactory.create()

	val state: StateFlow<SignInStore.State> = store.stateFlow(viewModelScope)

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					SignInStore.Label.NavigateToHome         -> router.navigateToHome()
					SignInStore.Label.NavigateToRegistration -> router.navigateToRegistration()
					SignInStore.Label.NavigateToWorkspace    -> router.navigateToWorkspace()
					SignInStore.Label.NavigateBack           -> router.navigateBack()
				}
			}
		}
	}

	fun accept(intent: SignInStore.Intent) {
		store.accept(intent)
	}
}