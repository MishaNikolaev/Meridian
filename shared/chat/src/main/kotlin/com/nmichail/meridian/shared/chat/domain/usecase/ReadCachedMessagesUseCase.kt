package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.ChatThread
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import javax.inject.Inject

class ReadCachedMessagesUseCase @Inject constructor(
	private val repository: ChatRepository,
) {

	operator fun invoke(chatId: String): ChatThread? = repository.readCachedMessages(chatId)
}
