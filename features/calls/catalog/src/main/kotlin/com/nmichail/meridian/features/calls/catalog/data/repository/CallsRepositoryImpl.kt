package com.nmichail.meridian.features.calls.catalog.data.repository

import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.core.network.error.GatewayCode
import com.nmichail.meridian.core.network.error.GatewayException
import com.nmichail.meridian.core.network.session.SessionRepository
import com.nmichail.meridian.features.calls.catalog.data.api.CallsApi
import com.nmichail.meridian.features.calls.catalog.data.mapper.toRecord
import com.nmichail.meridian.features.calls.catalog.data.model.CallHistoryItemDto
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRelay
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRecord
import com.nmichail.meridian.features.calls.catalog.domain.repository.CallsRepository
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatUseCase
import javax.inject.Inject

class CallsRepositoryImpl @Inject constructor(
	private val calls: CallsApi,
	private val readChatUseCase: ReadChatUseCase,
	private val networkConfig: NetworkConfig,
	private val sessionRepository: SessionRepository,
) : CallsRepository {

	override suspend fun loadCallIce(): CallRelay {
		val ice = calls.loadCallIce()
		return CallRelay(
			stunServer = ice.stunUrl.withHost(),
			turnServer = ice.turnUrl.withHost(),
			username = ice.turnUsername,
			password = ice.turnPassword,
		)
	}

	override suspend fun loadCalls(): List<CallRecord> {
		val userId = sessionRepository.getUserId().orEmpty()
		val chats = mutableMapOf<String, Chat?>()

		return loadHistory().map { item ->
			if (!chats.containsKey(item.chatId)) {
				chats[item.chatId] = loadHistoryChat(item.chatId)
			}
			item.toRecord(chats[item.chatId], userId)
		}
	}

	private suspend fun loadHistory(): Collection<CallHistoryItemDto> {
		val itemsById = linkedMapOf<String, CallHistoryItemDto>()
		val seenPageTokens = mutableSetOf<String>()
		var pageToken: String? = null

		do {
			val page = calls.loadCalls(pageToken)
			page.items.forEach { item -> itemsById.putIfAbsent(item.callId, item) }
			pageToken = page.nextPage?.takeIf { token -> token.isNotBlank() && seenPageTokens.add(token) }
		} while (pageToken != null)

		return itemsById.values
	}

	private suspend fun loadHistoryChat(chatId: String): Chat? = try {
		readChatUseCase(chatId)
	} catch (error: GatewayException) {
		when (error.code) {
			GatewayCode.CHAT_NOT_FOUND, GatewayCode.FORBIDDEN -> null
			else -> throw error
		}
	}

	private fun String.withHost(): String =
		replace(Regex("localhost|127\\.0\\.0\\.1"), networkConfig.host)
}