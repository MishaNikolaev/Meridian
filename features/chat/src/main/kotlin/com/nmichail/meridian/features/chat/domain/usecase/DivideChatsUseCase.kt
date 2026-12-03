package com.nmichail.meridian.features.chat.domain.usecase

import com.nmichail.meridian.features.chat.domain.entity.DividedChats
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatDiscussion
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import javax.inject.Inject

class DivideChatsUseCase @Inject constructor() {

	operator fun invoke(chats: List<Chat>, discussions: List<ChatDiscussion>): DividedChats = DividedChats(
		corporateChats = chats.filter { chat -> chat.isCorporate() },
		externalChats = chats.filter { chat -> !chat.isCorporate() },
		corporateDiscussions = discussions.filter { discussion -> discussion.isCorporate() },
		externalDiscussions = discussions.filter { discussion -> !discussion.isCorporate() },
	)
}

// TODO: это не должно быть в uc
private fun Chat.isCorporate(): Boolean = isCorporate(type, corporate)

private fun ChatDiscussion.isCorporate(): Boolean = isCorporate(type, corporate)

private fun isCorporate(type: ChatType, corporate: Boolean): Boolean = when {
	type == ChatType.DIRECT && !corporate -> false
	else                                  -> true
}