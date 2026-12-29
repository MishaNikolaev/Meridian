package com.nmichail.meridian.features.dev.networkselection.domain.usecase

import com.nmichail.meridian.features.dev.networkselection.domain.repository.MockRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class IsMockUseCaseTest {

	private val repository: MockRepository = mock()
	private val useCase = IsMockUseCase(repository)

	@Test
	fun `invoke EXPECT repository mock state`() {
		whenever(repository.isMock()) doReturn true

		val actual = useCase()

		assertEquals(true, actual)
	}
}