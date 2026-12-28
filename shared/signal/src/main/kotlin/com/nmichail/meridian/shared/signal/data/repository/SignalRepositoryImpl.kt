package com.nmichail.meridian.shared.signal.data.repository

import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import com.nmichail.meridian.shared.chat.domain.repository.ChatSecret
import com.nmichail.meridian.shared.signal.data.api.SignalApi
import com.nmichail.meridian.shared.signal.data.dto.RecipientDeviceDto
import com.nmichail.meridian.shared.signal.data.dto.SignalRequestDto
import com.nmichail.meridian.shared.signal.domain.entity.SignalCall
import com.nmichail.meridian.shared.signal.domain.repository.SignalRepository
import javax.inject.Inject

class SignalRepositoryImpl @Inject constructor(
	private val signalApi: SignalApi,
	private val chatRepository: ChatRepository,
	private val chatSecret: ChatSecret,
) : SignalRepository {

	private val devicesByChat = mutableMapOf<String, List<String>>()

	override suspend fun sendSignal(call: SignalCall, body: String) {
		val cipher = chatSecret.encrypt(call.chatId, body)
		val devices = readDevices(call.chatId)
		signalApi.sendSignal(
			callId = call.callId,
			body = SignalRequestDto(
				devices.map { deviceId ->
					RecipientDeviceDto(deviceId = deviceId, body = cipher)
				},
			),
		).execute()
	}

	override suspend fun loadSignals(call: SignalCall): List<String> =
		signalApi.loadSignals(call.callId).mapNotNull { message ->
			chatSecret.decrypt(call.chatId, message.body).takeIf { plain -> plain.isNotEmpty() }
		}

	private suspend fun readDevices(chatId: String): List<String> {
		devicesByChat[chatId]?.let { cached -> return cached }
		return loadDevices(chatId).also { loaded -> devicesByChat[chatId] = loaded }
	}

	private suspend fun loadDevices(chatId: String): List<String> {
		val distinct = chatRepository.readPeerDeviceIds(chatId)
		if (distinct.isEmpty()) {
			throw IllegalStateException("Chat devices are missing")
		}
		return distinct
	}
}
