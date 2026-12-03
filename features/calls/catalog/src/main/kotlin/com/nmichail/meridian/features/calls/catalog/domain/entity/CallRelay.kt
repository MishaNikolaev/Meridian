package com.nmichail.meridian.features.calls.catalog.domain.entity

data class CallRelay(
	val stunServer: String,
	val turnServer: String,
	val username: String,
	val password: String,
)