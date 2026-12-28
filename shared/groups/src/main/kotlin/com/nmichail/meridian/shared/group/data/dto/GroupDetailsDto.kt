package com.nmichail.meridian.shared.group.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class GroupDetailsDto(
	val chat: GroupChatDto,
)