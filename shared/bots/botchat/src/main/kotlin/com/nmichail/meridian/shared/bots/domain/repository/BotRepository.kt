package com.nmichail.meridian.shared.bots.domain.repository

import com.nmichail.meridian.shared.bots.domain.entity.BotCard
import com.nmichail.meridian.shared.bots.domain.entity.BotMessage

interface BotRepository {

	suspend fun getBotCard(botId: String): BotCard

	suspend fun getReviewBotCard(): BotCard

	suspend fun getJiraBotCard(): BotCard

	suspend fun getVacationBotCard(): BotCard

	suspend fun getConferenceBotCard(): BotCard

	suspend fun startBot(botId: String): BotCard

	suspend fun getBotMessages(botId: String): List<BotMessage>

	suspend fun sendBotMessage(botId: String, text: String): BotMessage

	suspend fun actBotMessage(botId: String, messageId: String, action: String): BotMessage
}