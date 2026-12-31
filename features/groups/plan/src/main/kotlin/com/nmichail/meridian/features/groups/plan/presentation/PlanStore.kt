package com.nmichail.meridian.features.groups.plan.presentation

import com.arkivanov.mvikotlin.core.store.Store
import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue

interface PlanStore : Store<PlanStore.Intent, PlanStore.State, PlanStore.Label> {

	sealed interface Intent {
		data class Load(
			val chatId: String,
			val groupTitle: String,
			val corporate: Boolean,
		) : Intent

		data object Back : Intent

		data class Scale(
			val scale: PlanScale,
		) : Intent

		data object Today : Intent

		data class OpenTask(
			val key: String,
		) : Intent

		data object CloseTask : Intent

		data object OpenEpic : Intent

		data class OpenIssue(
			val url: String,
		) : Intent

		data object Discuss : Intent
	}

	sealed interface State {
		data object Initial : State

		data object Loading : State

		data class Content(
			val chatId: String,
			val groupTitle: String,
			val corporate: Boolean,
			val epicKey: String,
			val epicName: String,
			val epicUrl: String,
			val sprint: String,
			val tasks: List<JiraIssue>,
			val owners: Map<String, String>,
			val photos: Map<String, String>,
			val scale: PlanScale,
			val opened: JiraIssue?,
			val focusToday: Int,
		) : State

		data class Error(
			val chatId: String,
			val groupTitle: String,
			val corporate: Boolean,
			val message: Int,
		) : State
	}

	sealed interface Label {
		data object NavigateBack : Label

		data class NavigateToConversation(
			val chatId: String,
			val title: String,
			val corporate: Boolean,
		) : Label

		data class OpenUrl(
			val url: String,
		) : Label
	}
}