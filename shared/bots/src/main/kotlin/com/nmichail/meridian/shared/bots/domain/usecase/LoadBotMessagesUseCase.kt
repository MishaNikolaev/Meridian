package com.nmichail.meridian.shared.bots.domain.usecase

import com.nmichail.meridian.shared.bots.domain.entity.BotMessage
import com.nmichail.meridian.shared.bots.domain.repository.BotRepository
import javax.inject.Inject

class LoadBotMessagesUseCase @Inject constructor(
	private val repository: BotRepository,
) {

	suspend operator fun invoke(botId: String): List<BotMessage> = repository.getBotMessages(botId)
}