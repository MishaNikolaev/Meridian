package com.nmichail.meridian.features.calls.catalog.domain.usecase

import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference
import com.nmichail.meridian.shared.calls.domain.repository.ConferencesRepository
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class SavePlannedConferencesUseCaseTest {

	private val repository: ConferencesRepository = mock()
	private val useCase = SavePlannedConferencesUseCase(repository)
	private val planned = listOf(
		PlannedConference(
			code = "room",
			title = "Демо",
			details = "Среда, 8 октября, 16:00",
			photoId = "",
		),
	)

	@Test
	fun `invoke EXPECT repository save`() {
		useCase("self", planned)

		verify(repository).savePlanned("self", planned)
	}
}