package com.nmichail.meridian.shared.bots.domain.usecase

import com.nmichail.meridian.shared.bots.domain.entity.BotMessage
import com.nmichail.meridian.shared.bots.domain.repository.BotRepository
import javax.inject.Inject

class ActBotMessageUseCase @Inject constructor(
	private val repository: BotRepository,
) {

	suspend operator fun invoke(botId: String, messageId: String, action: String): BotMessage =
		repository.actBotMessage(botId, messageId, action)
}