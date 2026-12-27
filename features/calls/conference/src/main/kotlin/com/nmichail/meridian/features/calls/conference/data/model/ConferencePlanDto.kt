package com.nmichail.meridian.features.calls.conference.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ConferencePlanDto(
	val code: String,
	val record: Boolean,
)