package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.features.search.domain.repository.SearchRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class ReadRecentQueriesUseCaseTest {

	private val repository: SearchRepository = mock()
	private val useCase = ReadRecentQueriesUseCase(repository)

	@Test
	fun `no saved lines EXPECT no queries`() {
		whenever(repository.readSearchQueries()) doReturn emptyList()

		assertEquals(emptyList<String>(), useCase())
	}

	@Test
	fun `saved lines EXPECT queries`() {
		whenever(repository.readSearchQueries()) doReturn listOf("пуши", "Иванов")

		assertEquals(listOf("пуши", "Иванов"), useCase())
	}
}