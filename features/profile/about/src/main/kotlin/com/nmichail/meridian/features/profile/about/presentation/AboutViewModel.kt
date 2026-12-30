package com.nmichail.meridian.features.profile.about.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

class AboutViewModel @Inject constructor(
	storeFactory: AboutStoreFactory,
	private val router: AboutRouter,
) : MeridianViewModel() {

	private val store = storeFactory.create()

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					is AboutStore.Label.NavigateBack   -> router.navigateBack()
					is AboutStore.Label.OpenRepository -> router.openLink(label.url)
				}
			}
		}
	}

	fun accept(intent: AboutStore.Intent) {
		store.accept(intent)
	}

	override fun onCleared() {
		store.dispose()
		super.onCleared()
	}
}