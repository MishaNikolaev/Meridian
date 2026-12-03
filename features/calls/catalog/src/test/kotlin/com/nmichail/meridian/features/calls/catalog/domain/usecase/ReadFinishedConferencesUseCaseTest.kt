package com.nmichail.meridian.features.calls.catalog.domain.usecase

import com.nmichail.meridian.features.calls.catalog.domain.repository.CallsRepository
import com.nmichail.meridian.features.calls.conference.domain.entity.FinishedConference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class ReadFinishedConferencesUseCaseTest {

	private val repository: CallsRepository = mock()
	private val useCase = ReadFinishedConferencesUseCase(repository)
	private val finished = listOf(
		FinishedConference(
			title = "План",
			participants = 2,
			startedAt = 1,
			endedAt = 2,
		),
	)

	@Test
	fun `invoke EXPECT repository conferences`() {
		whenever(repository.readFinished("self")) doReturn finished

		val actual = useCase("self")

		assertEquals(finished, actual)
	}
}