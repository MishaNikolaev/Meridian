package com.nmichail.meridian.features.groups.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GroupViewModel @Inject constructor(
	storeFactory: GroupStoreFactory,
	private val router: GroupRouter,
) : MeridianViewModel() {

	public override val store = storeFactory.create()

	val state: StateFlow<GroupStore.State> = store.stateFlow(viewModelScope)

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					is GroupStore.Label.NavigateBack           -> router.navigateBack()
					is GroupStore.Label.NavigateToConversation -> router.navigateToConversation(
						chatId = label.chatId,
						title = label.title,
						corporate = label.corporate,
						personId = label.personId,
					)

					is GroupStore.Label.Saved                  -> Unit
				}
			}
		}
	}

	fun accept(intent: GroupStore.Intent) {
		store.accept(intent)
	}
}