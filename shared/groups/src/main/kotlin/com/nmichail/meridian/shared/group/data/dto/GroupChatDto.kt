package com.nmichail.meridian.shared.group.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class GroupChatDto(
	val chatId: String,
	val title: String?,
	val description: String?,
	val photoId: String?,
)