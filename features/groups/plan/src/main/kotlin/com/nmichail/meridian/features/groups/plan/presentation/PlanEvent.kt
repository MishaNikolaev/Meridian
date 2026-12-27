package com.nmichail.meridian.features.groups.plan.presentation

sealed interface PlanEvent {
	data class OpenUrl(
		val url: String,
	) : PlanEvent
}