package com.nmichail.meridian.shared.signal.data.repository

import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import com.nmichail.meridian.shared.chat.domain.repository.ChatSecret
import com.nmichail.meridian.shared.signal.data.api.SignalApi
import com.nmichail.meridian.shared.signal.data.dto.SignalMessageDto
import com.nmichail.meridian.shared.signal.domain.entity.SignalCall
import com.nmichail.meridian.testutils.doThrowSafe
import io.ktor.client.statement.HttpStatement
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.any
import org.mockito.kotlin.check
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class SignalRepositoryImplTest {

	private val api: SignalApi = mock()
	private val chatRepository: ChatRepository = mock()
	private val chatSecret: ChatSecret = mock()
	private val statement: HttpStatement = mock()
	private val repository = SignalRepositoryImpl(
		api,
		chatRepository,
		chatSecret,
	)
	private val call = SignalCall(callId = "call-1", chatId = "chat-1")

	@Test
	fun `send signal EXPECT id_another devices`() = runTest {
		whenever(chatRepository.readPeerDeviceIds(call.chatId)) doReturn listOf("device-a", "device-b")
		whenever(chatSecret.encrypt(call.chatId, "offer")) doReturn "cipher"
		whenever(api.sendSignal(any(), any())) doReturn statement

		repository.sendSignal(call, "offer")

		verify(api).sendSignal(
			eq(call.callId),
			check { request ->
				assertEquals(
					listOf("device-a", "device-b"),
					request.devices.map { device -> device.deviceId },
				)
			},
		)
	}

	@Test
	fun `send again EXPECT devices read once`() = runTest {
		whenever(chatRepository.readPeerDeviceIds(call.chatId)) doReturn listOf("device-a")
		whenever(chatSecret.encrypt(call.chatId, "offer")) doReturn "cipher"
		whenever(chatSecret.encrypt(call.chatId, "ice")) doReturn "cipher"
		whenever(api.sendSignal(any(), any())) doReturn statement

		repository.sendSignal(call, "offer")
		repository.sendSignal(call, "ice")

		verify(chatRepository).readPeerDeviceIds(call.chatId)
	}

	@Test
	fun `missing session EXPECT illegal state`() = runTest {
		whenever(chatRepository.readPeerDeviceIds(call.chatId)) doThrowSafe IllegalStateException("Session user is missing")

		assertThrows<IllegalStateException> {
			repository.sendSignal(call, "offer")
		}
	}

	@Test
	fun `no devices EXPECT illegal state`() = runTest {
		whenever(chatRepository.readPeerDeviceIds(call.chatId)) doReturn emptyList()

		assertThrows<IllegalStateException> {
			repository.sendSignal(call, "offer")
		}
	}

	@Test
	fun `load signals EXPECT plain text`() = runTest {
		whenever(chatSecret.decrypt(call.chatId, "cipher")) doReturn "answer"
		whenever(chatSecret.decrypt(call.chatId, "###")) doReturn ""
		whenever(api.loadSignals(call.callId)) doReturn listOf(
			SignalMessageDto(senderDeviceId = "device-a", body = "cipher"),
			SignalMessageDto(senderDeviceId = "device-b", body = "###"),
		)

		val actual = repository.loadSignals(call)

		assertEquals(listOf("answer"), actual)
	}
}
