package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.features.search.domain.repository.SearchRepository
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class RememberRecentQueryUseCaseTest {

	private val repository: SearchRepository = mock()
	private val useCase = RememberRecentQueryUseCase(repository)

	@Test
	fun `remember EXPECT trimmed query first`() {
		whenever(repository.readSearchQueries()) doReturn listOf("пуши")

		useCase("  Иванов  ")

		verify(repository).saveSearchQueries(listOf("Иванов", "пуши"))
	}

	@Test
	fun `same query EXPECT moved first`() {
		whenever(repository.readSearchQueries()) doReturn listOf("пуши", "Иванов")

		useCase("Иванов")

		verify(repository).saveSearchQueries(listOf("Иванов", "пуши"))
	}

	@Test
	fun `blank EXPECT nothing saved`() {
		useCase("   ")

		verify(repository, never()).saveSearchQueries(any())
	}
}