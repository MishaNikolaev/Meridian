package com.nmichail.meridian.shared.chat.data.mapper

import com.nmichail.meridian.shared.chat.data.dto.ChatMemberDto
import com.nmichail.meridian.shared.chat.data.dto.UserCardDto
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson

fun UserCardDto.toEntity(photoId: String = ""): ChatPerson =
	ChatPerson(
		userId = userId,
		username = username,
		displayName = displayName,
		role = "",
		photoId = photoId,
	)

fun ChatMemberDto.toEntity(photoId: String = ""): ChatPerson =
	ChatPerson(
		userId = userId,
		username = username,
		displayName = displayName,
		role = role,
		photoId = photoId,
	)

fun List<ChatMemberDto>.displayName(userId: String?): String =
	firstOrNull { member -> member.userId == userId }?.displayName.orEmpty()
