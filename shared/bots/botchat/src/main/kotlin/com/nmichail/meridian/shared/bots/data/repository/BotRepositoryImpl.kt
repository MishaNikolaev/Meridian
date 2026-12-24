package com.nmichail.meridian.shared.bots.data.repository

import com.nmichail.meridian.shared.bots.data.api.BotApi
import com.nmichail.meridian.shared.bots.data.datasource.BotMessageDataSource
import com.nmichail.meridian.shared.bots.data.dto.BotActionRequestDto
import com.nmichail.meridian.shared.bots.data.dto.BotTextDto
import com.nmichail.meridian.shared.bots.data.mapper.toCard
import com.nmichail.meridian.shared.bots.data.mapper.toMessage
import com.nmichail.meridian.shared.bots.domain.entity.Bot
import com.nmichail.meridian.shared.bots.domain.entity.BotCard
import com.nmichail.meridian.shared.bots.domain.entity.BotMessage
import com.nmichail.meridian.shared.bots.domain.repository.BotRepository
import javax.inject.Inject

class BotRepositoryImpl @Inject constructor(
	private val api: BotApi,
	private val messages: BotMessageDataSource,
) : BotRepository {

	override suspend fun getBotCard(botId: String): BotCard = api.getBotCard(botId).toCard()

	override suspend fun getReviewBotCard(): BotCard = api.getBotCard(Bot(bot = "review").bot).toCard()

	override suspend fun getJiraBotCard(): BotCard = api.getBotCard(Bot(bot = "jira").bot).toCard()

	override suspend fun getVacationBotCard(): BotCard = api.getBotCard(Bot(bot = "vacation").bot).toCard()

	override suspend fun getConferenceBotCard(): BotCard = api.getBotCard(Bot(bot = "conference").bot).toCard()

	override suspend fun startBot(botId: String): BotCard = api.startBot(botId).toCard()

	override suspend fun getBotMessages(botId: String): List<BotMessage> =
		try {
			val loaded = api.getBotMessages(botId).messages
			messages.saveBotMessages(botId, loaded)
			loaded.map { it.toMessage() }
		} catch (error: Exception) {
			messages.loadBotMessages(botId).map { it.toMessage() }.ifEmpty { throw error }
		}

	override suspend fun sendBotMessage(botId: String, text: String): BotMessage =
		api.sendBotMessage(botId, BotTextDto(text)).toMessage()

	override suspend fun actBotMessage(botId: String, messageId: String, action: String): BotMessage =
		api.actBotMessage(botId, BotActionRequestDto(messageId, action)).toMessage()
}