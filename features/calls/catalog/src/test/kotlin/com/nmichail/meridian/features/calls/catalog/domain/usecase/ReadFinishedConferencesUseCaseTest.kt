package com.nmichail.meridian.features.calls.catalog.domain.usecase

import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference
import com.nmichail.meridian.shared.calls.domain.repository.ConferencesRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class ReadFinishedConferencesUseCaseTest {

	private val repository: ConferencesRepository = mock()
	private val useCase = ReadFinishedConferencesUseCase(repository)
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
	fun `invoke EXPECT repository conferences`() {
		whenever(repository.readFinished("self")) doReturn finished

		val actual = useCase("self")

		assertEquals(finished, actual)
	}
}