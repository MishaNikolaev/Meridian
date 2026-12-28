package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.ChatThread
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class ReadCachedMessagesUseCaseTest {
	private val repository: ChatRepository = mock()
	private val useCase = ReadCachedMessagesUseCase(repository)
	private val thread = ChatThread(
		lines = emptyList(),
		members = 2,
		readUpTo = null,
		reactions = emptyMap(),
		reactionViewers = emptyMap(),
		people = emptyList(),
		selfName = "",
		description = "",
		photoId = "",
		writable = true,
		type = ChatType.GROUP,
	)

	@Test
	fun `missing chat EXPECT null`() {
		whenever(repository.readCachedMessages("1")) doReturn null

		assertEquals(null, useCase("1"))
	}

	@Test
	fun `stored thread EXPECT thread`() {
		whenever(repository.readCachedMessages("1")) doReturn thread

		assertEquals(thread, useCase("1"))
	}
}
