package com.nmichail.meridian.features.bots.botcard.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BotCardViewModel @Inject constructor(
	storeFactory: BotCardStoreFactory,
	private val router: BotCardRouter,
) : MeridianViewModel() {

	override val store = storeFactory.create()

	val state: StateFlow<BotCardStore.State> = store.stateFlow(viewModelScope)

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					is BotCardStore.Label.NavigateBack -> router.navigateBack()
				}
			}
		}
	}

	fun accept(intent: BotCardStore.Intent) {
		store.accept(intent)
	}
}