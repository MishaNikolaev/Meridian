package com.nmichail.meridian.features.calls.catalog.domain.usecase

import com.nmichail.meridian.features.calls.catalog.domain.repository.CallsRepository
import com.nmichail.meridian.features.calls.conference.domain.entity.FinishedConference
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class SaveFinishedConferencesUseCaseTest {

	private val repository: CallsRepository = mock()
	private val useCase = SaveFinishedConferencesUseCase(repository)
	private val finished = listOf(
		FinishedConference(
			title = "План",
			participants = 2,
			startedAt = 1,
			endedAt = 2,
		),
	)

	@Test
	fun `invoke EXPECT repository save`() {
		useCase("self", finished)

		verify(repository).saveFinished("self", finished)
	}
}