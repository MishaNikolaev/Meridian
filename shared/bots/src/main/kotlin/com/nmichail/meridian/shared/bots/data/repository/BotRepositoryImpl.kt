package com.nmichail.meridian.shared.bots.data.repository

import com.nmichail.meridian.shared.bots.data.api.BotApi
import com.nmichail.meridian.shared.bots.data.datasource.BotMessageDataSource
import com.nmichail.meridian.shared.bots.data.dto.BotActionRequestDto
import com.nmichail.meridian.shared.bots.data.dto.BotTextDto
import com.nmichail.meridian.shared.bots.data.mapper.toCard
import com.nmichail.meridian.shared.bots.data.mapper.toMessage
import com.nmichail.meridian.shared.bots.domain.entity.BotCard
import com.nmichail.meridian.shared.bots.domain.entity.BotMessage
import com.nmichail.meridian.shared.bots.domain.repository.BotRepository
import javax.inject.Inject

class BotRepositoryImpl @Inject constructor(
	private val api: BotApi,
	private val messages: BotMessageDataSource,
) : BotRepository {

	override suspend fun getBotCard(): BotCard = api.getBotCard().toCard()

	override suspend fun startBot(): BotCard = api.startBot().toCard()

	override suspend fun getBotMessages(): List<BotMessage> =
		try {
			val loaded = api.getBotMessages().messages
			messages.saveBotMessages(loaded)
			loaded.map { it.toMessage() }
		} catch (error: Exception) {
			messages.loadBotMessages().map { it.toMessage() }.ifEmpty { throw error }
		}

	override suspend fun sendBotMessage(text: String): BotMessage = api.sendBotMessage(BotTextDto(text)).toMessage()

	override suspend fun actBotMessage(messageId: String, action: String): BotMessage =
		api.actBotMessage(BotActionRequestDto(messageId, action)).toMessage()
}