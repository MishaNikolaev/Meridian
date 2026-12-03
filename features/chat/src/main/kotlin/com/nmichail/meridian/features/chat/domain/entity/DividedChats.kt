package com.nmichail.meridian.features.chat.domain.entity

import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatDiscussion

data class DividedChats(
	val corporateChats: List<Chat>,
	val externalChats: List<Chat>,
	val corporateDiscussions: List<ChatDiscussion>,
	val externalDiscussions: List<ChatDiscussion>,
)