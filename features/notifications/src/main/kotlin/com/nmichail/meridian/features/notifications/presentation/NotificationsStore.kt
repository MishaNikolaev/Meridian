package com.nmichail.meridian.features.notifications.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent

interface NotificationsStore : Store<NotificationsStore.Intent, NotificationsStore.State, NotificationsStore.Label> {

	sealed interface Intent {
		data object Load : Intent

		data object NavigateBack : Intent

		data class Open(
			val event: NotificationEvent,
		) : Intent
	}

	sealed interface State {
		data object Initial : State

		data object Loading : State

		data class Content(
			val events: List<NotificationEvent>,
		) : State

		data class Error(
			val message: Int,
		) : State
	}

	sealed interface Label {
		data object NavigateBack : Label

		data class NavigateToConversation(
			val chatId: String,
			val title: String,
			val corporate: Boolean,
			val personId: String,
			val rootMessageId: String?,
			val focusedMessageId: String?,
		) : Label

		data class NavigateToIncomingCall(
			val chatId: String,
			val title: String,
			val personId: String,
			val callId: String,
			val video: Boolean,
		) : Label
	}
}