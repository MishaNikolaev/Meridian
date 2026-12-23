package com.nmichail.meridian.shared.bots.data.api

import com.nmichail.meridian.shared.bots.data.dto.BotActionRequestDto
import com.nmichail.meridian.shared.bots.data.dto.BotCardDto
import com.nmichail.meridian.shared.bots.data.dto.BotMessageDto
import com.nmichail.meridian.shared.bots.data.dto.BotMessagesDto
import com.nmichail.meridian.shared.bots.data.dto.BotTextDto
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path

interface BotApi {

	@GET("api/gateway/bots/{botId}")
	suspend fun getBotCard(@Path("botId") botId: String): BotCardDto

	@POST("api/gateway/bots/{botId}/start")
	suspend fun startBot(@Path("botId") botId: String): BotCardDto

	@GET("api/gateway/bots/{botId}/messages")
	suspend fun getBotMessages(@Path("botId") botId: String): BotMessagesDto

	@POST("api/gateway/bots/{botId}/messages")
	suspend fun sendBotMessage(@Path("botId") botId: String, @Body body: BotTextDto): BotMessageDto

	@POST("api/gateway/bots/{botId}/actions")
	suspend fun actBotMessage(@Path("botId") botId: String, @Body body: BotActionRequestDto): BotMessageDto
}