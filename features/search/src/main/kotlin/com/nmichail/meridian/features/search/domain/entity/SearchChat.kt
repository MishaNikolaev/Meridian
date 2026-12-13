package com.nmichail.meridian.features.search.domain.entity

data class SearchChat(
	val id: String,
	val title: String,
	val lastMessage: String,
	val sentAt: String?,
	val personId: String,
	val photoId: String,
	val corporate: Boolean,
	val direct: Boolean,
	val fileName: String,
)