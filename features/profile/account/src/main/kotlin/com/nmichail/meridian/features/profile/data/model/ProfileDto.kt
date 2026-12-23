package com.nmichail.meridian.features.profile.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
	val displayName: String,
	val statusText: String?,
	val position: String?,
	val department: String?,
	val division: String?,
	val email: String?,
	val photoId: String?,
)