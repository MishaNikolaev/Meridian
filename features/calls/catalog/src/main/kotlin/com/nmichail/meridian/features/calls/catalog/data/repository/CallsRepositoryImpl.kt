package com.nmichail.meridian.features.calls.catalog.data.repository

import com.nmichail.meridian.core.network.config.NetworkConfig
import com.nmichail.meridian.core.network.session.SessionRepository
import com.nmichail.meridian.features.calls.catalog.data.api.CallsApi
import com.nmichail.meridian.features.calls.catalog.data.mapper.toRecord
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
		val chats = mutableMapOf<String, Chat>()

		return calls.loadCalls().items.map { item ->
			val chat = chats.getOrPut(item.chatId) {
				readChatUseCase(item.chatId)
			}
			item.toRecord(chat, userId)
		}
	}

	private fun String.withHost(): String =
		replace(Regex("localhost|127\\.0\\.0\\.1"), networkConfig.host)
}