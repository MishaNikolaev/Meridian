package com.nmichail.meridian.features.dev.networkselection.domain.usecase

import com.nmichail.meridian.features.dev.networkselection.domain.repository.MockRepository
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class SetMockUseCaseTest {

	private val repository: MockRepository = mock()
	private val useCase = SetMockUseCase(repository)

	@Test
	fun `invoke EXPECT repository set mock`() {
		useCase(true)

		verify(repository).setMock(true)
	}
}