package com.nmichail.meridian.features.person.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class PersonDto(
	val name: String,
	val position: String,
	val department: String,
	val division: String,
	val office: String,
	val server: String,
	val status: String,
	val vacationUntil: String,
	val manager: String,
	val managerId: String,
	val email: String,
	val phone: String,
	val photo: String,
	val online: Boolean = false,
	val lastSeenAt: String = "",
)