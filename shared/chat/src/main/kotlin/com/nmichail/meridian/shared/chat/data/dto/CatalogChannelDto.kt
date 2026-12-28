package com.nmichail.meridian.shared.chat.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class CatalogChannelDto(
	val chatId: String,
	val title: String,
	val description: String,
	val preview: String,
	val sentAt: String?,
	val unreadCount: Int,
	val joined: Boolean,
)