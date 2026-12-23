package com.nmichail.meridian.features.groups.info.presentation

import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue

sealed interface PlanState {
	data object Initial : PlanState

	data object Loading : PlanState

	data class Content(
		val chatId: String,
		val groupTitle: String,
		val corporate: Boolean,
		val epicKey: String,
		val epicName: String,
		val epicUrl: String,
		val sprint: String,
		val tasks: List<JiraIssue>,
		val owners: Map<String, PlanOwner>,
		val scale: PlanScale,
		val opened: JiraIssue?,
		val focusToday: Int,
	) : PlanState

	data class Error(
		val message: Int,
	) : PlanState
}

data class PlanOwner(
	val name: String,
	val photoId: String,
	val photoUri: String,
)