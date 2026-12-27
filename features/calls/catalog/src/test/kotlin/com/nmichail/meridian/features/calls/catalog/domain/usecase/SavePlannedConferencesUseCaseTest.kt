package com.nmichail.meridian.features.calls.catalog.domain.usecase

import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference
import com.nmichail.meridian.shared.calls.domain.repository.ConferencesRepository
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

@ExtendWith(TestCoroutineExtension::class)
class SavePlannedConferencesUseCaseTest {

	private val repository: ConferencesRepository = mock()
	private val useCase = SavePlannedConferencesUseCase(repository)
	private val planned = listOf(
		PlannedConference(
			code = "room",
			title = "Демо",
			details = "Среда, 8 октября, 16:00",
			photoId = "",
			organizerId = "self",
			guests = emptyList(),
			startsAt = 0,
			endsAt = 0,
			record = false,
			opened = false,
		),
	)

	@Test
	fun `invoke EXPECT repository save`() = runTest {
		useCase("self", planned)

		verify(repository).savePlanned("self", planned)
	}
}