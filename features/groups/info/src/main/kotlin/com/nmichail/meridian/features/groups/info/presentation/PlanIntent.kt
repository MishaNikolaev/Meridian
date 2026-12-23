package com.nmichail.meridian.features.groups.info.presentation

sealed interface PlanIntent {
	data class Load(
		val chatId: String,
		val groupTitle: String,
		val corporate: Boolean,
	) : PlanIntent

	data object Back : PlanIntent

	data class Scale(
		val scale: PlanScale,
	) : PlanIntent

	data object Today : PlanIntent

	data class OpenTask(
		val key: String,
	) : PlanIntent

	data object CloseTask : PlanIntent

	data object OpenEpic : PlanIntent

	data class OpenIssue(
		val url: String,
	) : PlanIntent

	data object Discuss : PlanIntent
}