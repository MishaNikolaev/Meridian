package com.nmichail.meridian.shared.busy.domain.entity

data class BusyPerson(
	val userId: String,
	val name: String,
	val slots: Set<Int>,
)
