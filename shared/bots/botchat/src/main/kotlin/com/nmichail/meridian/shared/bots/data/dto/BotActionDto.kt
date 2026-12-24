package com.nmichail.meridian.shared.bots.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class BotActionDto(
	val id: String,
	val label: String,
)