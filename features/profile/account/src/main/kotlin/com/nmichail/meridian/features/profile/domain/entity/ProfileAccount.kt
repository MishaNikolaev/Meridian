package com.nmichail.meridian.features.profile.domain.entity

data class ProfileAccount(
	val name: String,
	val email: String,
	val status: String,
	val vacationUntil: String,
	val position: String,
	val department: String,
	val division: String,
	val manager: String,
	val managerId: String,
	val host: String,
	val photo: String,
	val userId: String,
	val online: Boolean,
	val lastSeenAt: String,
)