package com.nmichail.meridian.features.calls.catalog.data.repository

import com.nmichail.meridian.core.network.error.ForbiddenException
import com.nmichail.meridian.core.network.session.SessionRepository
import com.nmichail.meridian.features.calls.catalog.data.api.CallsApi
import com.nmichail.meridian.features.calls.catalog.data.mapper.toRecord
import com.nmichail.meridian.features.calls.catalog.data.model.CallHistoryItemDto
import com.nmichail.meridian.features.calls.catalog.data.model.CallHistoryPageDto
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatUseCase
import com.nmichail.meridian.testutils.doThrowSafe
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class CallsRepositoryImplTest {
	private val calls: CallsApi = mock()
	private val readChatUseCase: ReadChatUseCase = mock()
	private val sessionRepository: SessionRepository = mock()
	private val repository = CallsRepositoryImpl(
		calls = calls,
		readChatUseCase = readChatUseCase,
		networkConfig = mock(),
		sessionRepository = sessionRepository,
	)

	private val groupCall = CallHistoryItemDto(
		callId = "group-call",
		chatId = "group",
		initiatorUserId = "another-member",
		media = "AUDIO",
		state = "ACCEPTED",
		startedAt = "2026-01-01T10:00:00Z",
		endedAt = null,
		participation = "MISSED",
	)
	private val cancelledCall = groupCall.copy(
		callId = "cancelled",
		state = "ENDED",
		endedAt = "2026-01-01T10:00:05Z",
		participation = "INVITED",
	)
	private val declinedCall = groupCall.copy(state = "MISSED", participation = "DECLINED")
	private val outgoingCall = groupCall.copy(initiatorUserId = "me", state = "MISSED", participation = "JOINED")
	private val firstPage = CallHistoryPageDto(items = listOf(outgoingCall), nextPage = "50")
	private val secondPage = CallHistoryPageDto(items = listOf(cancelledCall), nextPage = null)

	@Test
	fun `load history EXPECT missed call from later page`() = runTest {
		whenever(sessionRepository.getUserId()) doReturn "me"
		whenever(calls.loadCalls(null)) doReturn firstPage
		whenever(calls.loadCalls("50")) doReturn secondPage
		whenever(readChatUseCase(groupCall.chatId)) doThrowSafe ForbiddenException(httpStatus = 403)

		val records = repository.loadCalls()

		assertEquals(CallPhase.MISSED, records[1].phase)
	}

	@Test
	fun `map accepted group call EXPECT missed for invited participant who did not answer`() {
		val record = groupCall.toRecord(chat = null, userId = "me")

		assertEquals(CallPhase.MISSED, record.phase)
	}

	@Test
	fun `map declined invitation EXPECT declined status`() {
		val record = declinedCall.toRecord(chat = null, userId = "me")

		assertEquals(CallPhase.DECLINED, record.phase)
	}
}