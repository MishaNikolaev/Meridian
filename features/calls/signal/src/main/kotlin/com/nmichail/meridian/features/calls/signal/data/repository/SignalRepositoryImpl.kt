package com.nmichail.meridian.features.calls.signal.data.repository

import com.nmichail.meridian.core.network.session.SessionRepository
import com.nmichail.meridian.features.calls.signal.data.api.SignalApi
import com.nmichail.meridian.features.calls.signal.data.dto.RecipientDeviceDto
import com.nmichail.meridian.features.calls.signal.data.dto.SignalRequestDto
import com.nmichail.meridian.features.calls.signal.domain.entity.SignalCall
import com.nmichail.meridian.features.calls.signal.domain.repository.SignalRepository
import com.nmichail.meridian.shared.chat.data.api.ChatApi
import com.nmichail.meridian.shared.chat.data.cipher.ChatCipher
import com.nmichail.meridian.shared.chat.data.datasource.MemberDataSource
import javax.inject.Inject

class SignalRepositoryImpl @Inject constructor(
	private val signalApi: SignalApi,
	private val chatApi: ChatApi,
	private val memberDataSource: MemberDataSource,
	private val sessionRepository: SessionRepository,
) : SignalRepository {

	private val devicesByChat = mutableMapOf<String, List<String>>()

	override suspend fun sendSignal(call: SignalCall, body: String) {
		val cipher = ChatCipher.encrypt(call.chatId, body)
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
			ChatCipher.decrypt(call.chatId, message.body).takeIf { plain -> plain.isNotEmpty() }
		}

	private suspend fun readDevices(chatId: String): List<String> {
		devicesByChat[chatId]?.let { cached -> return cached }
		return loadDevices(chatId).also { loaded -> devicesByChat[chatId] = loaded }
	}

	private suspend fun loadDevices(chatId: String): List<String> {
		val user = sessionRepository.getUserId() ?: throw IllegalStateException("Session user is missing")
		val next = mutableListOf<String>()
		for (member in chatApi.getChat(chatId).members) {
			if (member.userId == user) {
				continue
			}
			for (device in memberDataSource.getKeys(member.userId).devices) {
				next += device.deviceId
			}
		}
		val distinct = next.distinct()
		if (distinct.isEmpty()) {
			throw IllegalStateException("Chat devices are missing")
		}
		return distinct
	}
}