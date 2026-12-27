package com.nmichail.meridian.features.calls.catalog.domain.usecase

import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference
import com.nmichail.meridian.shared.calls.domain.repository.ConferencesRepository
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class ReadPlannedConferencesUseCaseTest {

	private val repository: ConferencesRepository = mock()
	private val useCase = ReadPlannedConferencesUseCase(repository)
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
	fun `invoke EXPECT repository conferences`() = runTest {
		whenever(repository.readPlanned("self")) doReturn planned

		val actual = useCase("self")

		assertEquals(planned, actual)
	}
}