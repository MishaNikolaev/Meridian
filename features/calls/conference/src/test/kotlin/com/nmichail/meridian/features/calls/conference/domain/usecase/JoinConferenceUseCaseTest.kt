package com.nmichail.meridian.features.calls.conference.domain.usecase

import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceAccess
import com.nmichail.meridian.features.calls.conference.domain.repository.ConferenceRepository
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class JoinConferenceUseCaseTest {

	private val repository: ConferenceRepository = mock()
	private val useCase = JoinConferenceUseCase(repository)
	private val code = "conference-code"
	private val access = ConferenceAccess(
		url = "wss://livekit.example.com",
		token = "conference-token",
		title = "",
		photo = "",
	)

	@Test
	fun `invoke EXPECT conference access from repository`() = runTest {
		whenever(repository.joinConference(code, "", "")) doReturn access

		val actual = useCase(code, "", "")

		assertEquals(access, actual)
	}
}