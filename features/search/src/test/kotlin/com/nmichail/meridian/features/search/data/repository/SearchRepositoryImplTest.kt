package com.nmichail.meridian.features.search.data.repository

import com.nmichail.meridian.features.search.data.datasource.SearchDataSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class SearchRepositoryImplTest {

	private val dataSource: SearchDataSource = mock()
	private val repository = SearchRepositoryImpl(dataSource)

	@Test
	fun `saved queries EXPECT queries`() {
		whenever(dataSource.readSearchQueries()) doReturn listOf("пуши", "Иванов")

		val actual = repository.readSearchQueries()

		assertEquals(listOf("пуши", "Иванов"), actual)
	}

	@Test
	fun `save EXPECT saved queries`() {
		val queries = listOf("пуши")

		repository.saveSearchQueries(queries)

		verify(dataSource).saveSearchQueries(queries)
	}
}