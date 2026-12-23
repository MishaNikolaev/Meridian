package com.nmichail.meridian.features.calls.signal.data.repository

import com.nmichail.meridian.core.network.session.SessionRepository
import com.nmichail.meridian.features.calls.signal.data.api.SignalApi
import com.nmichail.meridian.features.calls.signal.domain.entity.SignalCall
import com.nmichail.meridian.features.calls.signal.data.dto.SignalMessageDto
import com.nmichail.meridian.shared.chat.data.api.ChatApi
import com.nmichail.meridian.shared.chat.data.cipher.ChatCipher
import com.nmichail.meridian.shared.chat.data.datasource.MemberDataSource
import com.nmichail.meridian.shared.chat.data.dto.ChatDetailsDto
import com.nmichail.meridian.shared.chat.data.dto.ChatDto
import com.nmichail.meridian.shared.chat.data.dto.ChatMemberDto
import com.nmichail.meridian.shared.chat.data.dto.ChatTypeDto
import com.nmichail.meridian.shared.chat.data.dto.DeviceBundleDto
import com.nmichail.meridian.shared.chat.data.dto.KeyDto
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
	private val chatApi: ChatApi = mock()
	private val memberDataSource: MemberDataSource = mock()
	private val sessionRepository: SessionRepository = mock()
	private val statement: HttpStatement = mock()
	private val repository = SignalRepositoryImpl(
		api,
		chatApi,
		memberDataSource,
		sessionRepository,
	)
	private val call = SignalCall(callId = "call-1", chatId = "chat-1")
	private val chat = ChatDetailsDto(
		chat = ChatDto(
			chatId = "chat-1",
			type = ChatTypeDto.DIRECT,
			title = "Анна",
			personId = null,
			personName = null,
			unreadCount = 0,
			lastMessage = null,
			lastDiscussion = null,
			corporate = true,
			description = null,
			photoId = null,
		),
		members = listOf(
			ChatMemberDto(userId = "self", username = "chief", displayName = "Сергей", role = "", photoId = null),
			ChatMemberDto(userId = "id_another", username = "anna", displayName = "Анна", role = "", photoId = null),
		),
	)

	@Test
	fun `send signal EXPECT id_another devices`() = runTest {
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(chatApi.getChat(call.chatId)) doReturn chat
		whenever(memberDataSource.getKeys("id_another")) doReturn KeyDto(
			userId = "id_another",
			devices = listOf(
				DeviceBundleDto("device-a"),
				DeviceBundleDto("device-a"),
				DeviceBundleDto("device-b"),
			),
		)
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
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(chatApi.getChat(call.chatId)) doReturn chat
		whenever(memberDataSource.getKeys("id_another")) doReturn KeyDto(
			userId = "id_another",
			devices = listOf(DeviceBundleDto("device-a")),
		)
		whenever(api.sendSignal(any(), any())) doReturn statement

		repository.sendSignal(call, "offer")
		repository.sendSignal(call, "ice")

		verify(memberDataSource).getKeys("id_another")
	}

	@Test
	fun `missing session EXPECT illegal state`() = runTest {
		whenever(sessionRepository.getUserId()) doReturn null

		assertThrows<IllegalStateException> {
			repository.sendSignal(call, "offer")
		}
	}

	@Test
	fun `no devices EXPECT illegal state`() = runTest {
		whenever(sessionRepository.getUserId()) doReturn "self"
		whenever(chatApi.getChat(call.chatId)) doReturn chat
		whenever(memberDataSource.getKeys("id_another")) doReturn KeyDto(
			userId = "id_another",
			devices = emptyList()
		)

		assertThrows<IllegalStateException> {
			repository.sendSignal(call, "offer")
		}
	}

	@Test
	fun `load signals EXPECT plain text`() = runTest {
		val cipher = ChatCipher.encrypt(call.chatId, "answer")
		whenever(api.loadSignals(call.callId)) doReturn listOf(
			SignalMessageDto(senderDeviceId = "device-a", body = cipher),
			SignalMessageDto(senderDeviceId = "device-b", body = "###"),
		)

		val actual = repository.loadSignals(call)

		assertEquals(listOf("answer"), actual)
	}
}