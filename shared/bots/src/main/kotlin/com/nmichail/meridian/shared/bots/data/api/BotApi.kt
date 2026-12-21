package com.nmichail.meridian.shared.bots.data.api

import com.nmichail.meridian.shared.bots.data.dto.BotActionRequestDto
import com.nmichail.meridian.shared.bots.data.dto.BotCardDto
import com.nmichail.meridian.shared.bots.data.dto.BotMessageDto
import com.nmichail.meridian.shared.bots.data.dto.BotMessagesDto
import com.nmichail.meridian.shared.bots.data.dto.BotTextDto
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST

interface BotApi {

	@GET("api/gateway/bots/review")
	suspend fun getBotCard(): BotCardDto

	@POST("api/gateway/bots/review/start")
	suspend fun startBot(): BotCardDto

	@GET("api/gateway/bots/review/messages")
	suspend fun getBotMessages(): BotMessagesDto

	@POST("api/gateway/bots/review/messages")
	suspend fun sendBotMessage(@Body body: BotTextDto): BotMessageDto

	@POST("api/gateway/bots/review/actions")
	suspend fun actBotMessage(@Body body: BotActionRequestDto): BotMessageDto
}