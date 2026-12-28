package com.nmichail.meridian.shared.calls.domain.entity

data class CallRelay(
	val stunServer: String,
	val turnServer: String,
	val username: String,
	val password: String,
)
