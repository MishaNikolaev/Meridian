package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.ChatThread
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import javax.inject.Inject

class LoadMessagesUseCase @Inject constructor(
	private val repository: ChatRepository,
) {

	suspend operator fun invoke(chatId: String): ChatThread = repository.loadMessages(chatId)
}
