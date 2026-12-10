package com.nmichail.meridian.features.calls.catalog.domain.usecase

import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference
import com.nmichail.meridian.shared.calls.domain.repository.ConferencesRepository
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class SaveFinishedConferencesUseCaseTest {

	private val repository: ConferencesRepository = mock()
	private val useCase = SaveFinishedConferencesUseCase(repository)
	private val finished = listOf(
		FinishedConference(
			code = "",
			title = "План",
			participants = 2,
			startedAt = 1,
			endedAt = 2,
			photoId = "",
			faces = emptyList(),
		),
	)

	@Test
	fun `invoke EXPECT repository save`() {
		useCase("self", finished)

		verify(repository).saveFinished("self", finished)
	}
}