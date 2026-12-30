package com.nmichail.meridian.features.search.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SearchViewModel @Inject constructor(
	storeFactory: SearchStoreFactory,
	private val router: SearchRouter,
) : MeridianViewModel() {

	override val store = storeFactory.create()

	val state: StateFlow<SearchStore.State> = store.stateFlow(viewModelScope)

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					is SearchStore.Label.NavigateBack           -> router.navigateBack()
					is SearchStore.Label.NavigateToConversation -> router.navigateToConversation(
						chatId = label.chatId,
						title = label.title,
						corporate = label.corporate,
						personId = label.personId,
					)

					is SearchStore.Label.NavigateToPerson       -> router.navigateToPerson(
						userId = label.userId,
						corporate = label.corporate,
					)

					is SearchStore.Label.NavigateToAccount      -> router.navigateToAccount(
						id = label.id,
						name = label.name,
						phone = label.phone,
						photo = label.photo,
					)
				}
			}
		}
	}

	fun accept(intent: SearchStore.Intent) {
		store.accept(intent)
	}
}