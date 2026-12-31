package com.nmichail.meridian.features.notifications.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NotificationsViewModel @Inject constructor(
	storeFactory: NotificationsStoreFactory,
	private val router: NotificationsRouter,
) : MeridianViewModel() {

	override val store = storeFactory.create()

	val state: StateFlow<NotificationsStore.State> = store.stateFlow(viewModelScope)

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					is NotificationsStore.Label.NavigateBack           -> router.navigateBack()
					is NotificationsStore.Label.NavigateToConversation -> router.openConversation(
						chatId = label.chatId,
						title = label.title,
						corporate = label.corporate,
						personId = label.personId,
						rootMessageId = label.rootMessageId,
						focusedMessageId = label.focusedMessageId,
					)

					is NotificationsStore.Label.NavigateToIncomingCall -> router.openIncomingCall(
						chatId = label.chatId,
						title = label.title,
						personId = label.personId,
						callId = label.callId,
						video = label.video,
					)
				}
			}
		}
	}

	fun accept(intent: NotificationsStore.Intent) {
		store.accept(intent)
	}
}