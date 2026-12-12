package com.nmichail.meridian.features.search.domain.entity

data class SearchPerson(
	val id: String,
	val userId: String,
	val name: String,
	val photo: String,
	val subtitle: String,
	val corporate: Boolean,
	val phone: String,
)