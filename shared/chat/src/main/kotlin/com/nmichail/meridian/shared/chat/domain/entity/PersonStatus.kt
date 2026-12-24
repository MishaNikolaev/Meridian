package com.nmichail.meridian.shared.chat.domain.entity

data class PersonStatus(
	val online: Boolean,
	val lastSeenAt: String,
)