package com.nmichail.meridian.features.authorization.splash.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

class SplashViewModel @Inject constructor(
	storeFactory: SplashStoreFactory,
	private val router: SplashRouter,
) : MeridianViewModel() {

	override val store = storeFactory.create()

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					is SplashStore.Label.NavigateToHome   -> router.navigateToHome(label.targetScreen)
					is SplashStore.Label.NavigateToSignIn -> router.navigateToSignIn()
				}
			}
		}
	}

	fun accept(intent: SplashStore.Intent) {
		store.accept(intent)
	}
}