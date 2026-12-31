package com.nmichail.meridian.features.groups.info.presentation

import androidx.lifecycle.viewModelScope
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import com.nmichail.meridian.core.presentation.MeridianViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GroupInfoViewModel @Inject constructor(
	storeFactory: GroupInfoStoreFactory,
	private val router: GroupInfoRouter,
) : MeridianViewModel() {

	public override val store = storeFactory.create()

	val state: StateFlow<GroupInfoStore.State> = store.stateFlow(viewModelScope)

	init {
		viewModelScope.launch {
			store.labels.collect { label ->
				when (label) {
					is GroupInfoStore.Label.NavigateBack      -> router.navigateBack()
					is GroupInfoStore.Label.ExitChat          -> router.exitChat()
					is GroupInfoStore.Label.NavigateToEdit    -> router.navigateToEdit(
						chatId = label.chatId,
						title = label.title,
						description = label.description,
					)

					is GroupInfoStore.Label.NavigateToPerson  -> router.navigateToPerson(
						userId = label.userId,
						corporate = label.corporate,
					)

					is GroupInfoStore.Label.NavigateToMessage -> router.navigateToMessage(
						chatId = label.chatId,
						title = label.title,
						corporate = label.corporate,
						messageId = label.messageId,
						rootId = label.rootId,
					)

					is GroupInfoStore.Label.NavigateToCall    -> router.navigateToCall(
						chatId = label.chatId,
						title = label.title,
						video = label.video,
					)

					is GroupInfoStore.Label.NavigateToPlan    -> router.navigateToPlan(
						chatId = label.chatId,
						title = label.title,
						corporate = label.corporate,
					)

					is GroupInfoStore.Label.Opened,
					is GroupInfoStore.Label.VoiceReady,
					-> Unit
				}
			}
		}
	}

	fun accept(intent: GroupInfoStore.Intent) {
		store.accept(intent)
	}
}