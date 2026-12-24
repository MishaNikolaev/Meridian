package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.PersonStatus
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class LoadStatusUseCaseTest {

	private val repository: ChatRepository = mock()
	private val useCase = LoadStatusUseCase(repository)
	private val userId = "chief"

	val status = PersonStatus(
		online = false,
		lastSeenAt = "2026-12-24T09:06:00Z",
	)

	@Test
	fun `invoke EXPECT online status`() = runTest {
		val status = PersonStatus(
			online = true,
			lastSeenAt = "",
		)
		whenever(repository.loadStatus(userId)) doReturn status

		val actual = useCase(userId)

		assertEquals(status, actual)
	}

	@Test
	fun `invoke EXPECT offline last seen`() = runTest {
		whenever(repository.loadStatus(userId)) doReturn status

		val actual = useCase(userId)

		assertEquals(status, actual)
	}
}