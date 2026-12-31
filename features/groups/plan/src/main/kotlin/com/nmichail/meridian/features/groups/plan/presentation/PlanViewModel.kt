package com.nmichail.meridian.features.groups.plan.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PlanViewModel @Inject constructor(
	storeFactory: PlanStoreFactory,
	private val router: PlanRouter,
) : MeridianViewModel() {

	public override val store = storeFactory.create()

	val state: StateFlow<PlanStore.State> = store.stateFlow(viewModelScope)

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					is PlanStore.Label.NavigateBack           -> router.navigateBack()
					is PlanStore.Label.NavigateToConversation -> router.navigateToConversation(
						chatId = label.chatId,
						title = label.title,
						corporate = label.corporate,
					)

					is PlanStore.Label.OpenUrl                -> Unit
				}
			}
		}
	}

	fun accept(intent: PlanStore.Intent) {
		store.accept(intent)
	}
}