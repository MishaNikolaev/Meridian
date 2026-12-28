package com.nmichail.meridian.features.groups.plan.presentation

interface PlanRouter {

	fun navigateBack()

	fun navigateToConversation(
		chatId: String,
		title: String,
		corporate: Boolean,
	)
}