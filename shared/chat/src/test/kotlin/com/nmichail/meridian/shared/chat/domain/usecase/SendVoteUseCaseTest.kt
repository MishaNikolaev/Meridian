package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.Vote
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

@ExtendWith(TestCoroutineExtension::class)
class SendVoteUseCaseTest {

	private val repository: ChatRepository = mock()
	private val useCase = SendVoteUseCase(repository)

	@Test
	fun `invoke EXPECT repository send vote`() = runTest {
		val vote = Vote(pollId = "poll", option = 1, question = "Где обед?")

		useCase("1", vote)

		verify(repository).sendVote("1", vote)
	}
}