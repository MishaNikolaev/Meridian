package com.nmichail.meridian.shared.chat.domain.entity

data class CatalogChannel(
	val id: String,
	val title: String,
	val preview: String,
	val sentAt: String?,
	val unread: Int,
	val joined: Boolean,
)