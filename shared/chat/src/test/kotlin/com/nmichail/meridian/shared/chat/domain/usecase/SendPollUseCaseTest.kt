package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.Poll
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

@ExtendWith(TestCoroutineExtension::class)
class SendPollUseCaseTest {

	private val repository: ChatRepository = mock()
	private val useCase = SendPollUseCase(repository)

	@Test
	fun `invoke EXPECT repository send poll`() = runTest {
		val poll = Poll(
			question = "Где обед?",
			description = "",
			options = listOf("Кафе", "Офис"),
			correct = -1,
			solution = "",
			anonymous = false,
			revote = true,
		)

		useCase("1", "root", poll)

		verify(repository).sendPoll("1", "root", poll)
	}
}