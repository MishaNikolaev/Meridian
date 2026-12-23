package com.nmichail.meridian.features.groups.info.presentation

sealed interface PlanEvent {
	data class OpenUrl(
		val url: String,
	) : PlanEvent
}