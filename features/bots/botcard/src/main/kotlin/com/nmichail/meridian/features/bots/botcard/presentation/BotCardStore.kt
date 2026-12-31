package com.nmichail.meridian.features.bots.botcard.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.nmichail.meridian.shared.bots.domain.entity.BotCommand

interface BotCardStore : Store<BotCardStore.Intent, BotCardStore.State, BotCardStore.Label> {

	sealed interface Intent {
		data class Load(
			val botId: String,
		) : Intent

		data object Back : Intent

		data object Start : Intent

		data class Command(
			val command: String,
		) : Intent
	}

	sealed interface State {
		data object Initial : State

		data object Loading : State

		data class Content(
			val title: String,
			val subtitle: String,
			val description: String,
			val started: Boolean,
			val repository: String,
			val commands: List<BotCommand>,
			val starting: Boolean,
			val botId: String,
		) : State

		data class Error(
			val botId: String,
			val message: Int,
		) : State
	}

	sealed interface Label {
		data object NavigateBack : Label
	}
}
