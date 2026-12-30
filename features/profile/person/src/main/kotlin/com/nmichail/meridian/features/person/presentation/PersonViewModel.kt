package com.nmichail.meridian.features.person.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PersonViewModel @Inject constructor(
	storeFactory: PersonStoreFactory,
	private val router: PersonRouter,
) : MeridianViewModel() {

	override val store = storeFactory.create()

	val state: StateFlow<PersonStore.State> = store.stateFlow(viewModelScope)

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					PersonStore.Label.NavigateBack              -> router.navigateBack()
					is PersonStore.Label.NavigateToPerson       -> router.navigateToPerson(
						userId = label.userId,
						corporate = label.corporate,
					)

					is PersonStore.Label.NavigateToConversation -> router.navigateToConversation(
						chatId = label.chatId,
						title = label.title,
						corporate = label.corporate,
						personId = label.personId,
					)

					is PersonStore.Label.NavigateToCall         -> router.navigateToCall(
						chatId = label.chatId,
						title = label.title,
						personId = label.personId,
						video = label.video,
					)
				}
			}
		}
	}

	fun accept(intent: PersonStore.Intent) {
		store.accept(intent)
	}
}