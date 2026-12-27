package com.nmichail.meridian.shared.group.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class GroupPatchDto(
	val title: String,
	val description: String,
	val photoId: String?,
)
