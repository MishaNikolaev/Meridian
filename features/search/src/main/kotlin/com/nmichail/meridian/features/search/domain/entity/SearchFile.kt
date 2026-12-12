package com.nmichail.meridian.features.search.domain.entity

data class SearchFile(
	val chatId: String,
	val title: String,
	val fileName: String,
	val sentAt: String?,
	val personId: String,
	val corporate: Boolean,
	val direct: Boolean,
)