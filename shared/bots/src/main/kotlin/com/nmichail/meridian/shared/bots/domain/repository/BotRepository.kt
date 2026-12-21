package com.nmichail.meridian.shared.bots.domain.repository

import com.nmichail.meridian.shared.bots.domain.entity.BotCard
import com.nmichail.meridian.shared.bots.domain.entity.BotMessage

interface BotRepository {

	suspend fun getBotCard(): BotCard

	suspend fun startBot(): BotCard

	suspend fun getBotMessages(): List<BotMessage>

	suspend fun sendBotMessage(text: String): BotMessage

	suspend fun actBotMessage(messageId: String, action: String): BotMessage
}