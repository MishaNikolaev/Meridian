package com.nmichail.meridian.features.search.domain.entity

data class SearchMessage(
	val chatId: String,
	val title: String,
	val text: String,
	val sentAt: String?,
	val personId: String,
	val corporate: Boolean,
	val direct: Boolean,
)