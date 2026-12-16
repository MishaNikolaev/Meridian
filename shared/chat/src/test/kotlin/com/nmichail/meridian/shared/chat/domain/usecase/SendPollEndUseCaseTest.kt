package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.PollEnd
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

@ExtendWith(TestCoroutineExtension::class)
class SendPollEndUseCaseTest {

	private val repository: ChatRepository = mock()
	private val useCase = SendPollEndUseCase(repository)

	@Test
	fun `invoke EXPECT repository send poll end`() = runTest {
		val end = PollEnd(pollId = "poll")

		useCase("1", end)

		verify(repository).sendPollEnd("1", end)
	}
}