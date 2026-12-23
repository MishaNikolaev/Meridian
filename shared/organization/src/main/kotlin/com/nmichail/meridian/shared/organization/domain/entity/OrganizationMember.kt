package com.nmichail.meridian.shared.organization.domain.entity

data class OrganizationMember(
	val userId: String,
	val username: String,
	val displayName: String,
	val photoId: String,
)