package com.nmichail.meridian.shared.bots.domain.usecase

import com.nmichail.meridian.shared.bots.domain.entity.BotMessage
import com.nmichail.meridian.shared.bots.domain.repository.BotRepository
import javax.inject.Inject

class SendBotMessageUseCase @Inject constructor(
	private val repository: BotRepository,
) {

	suspend operator fun invoke(botId: String, text: String): BotMessage = repository.sendBotMessage(botId, text)
}
