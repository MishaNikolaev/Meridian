package com.nmichail.meridian.features.search.data.datasource

import android.content.SharedPreferences
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class SearchDataSourceImplTest {

	private val sharedPreferences: SharedPreferences = mock()
	private val editor: SharedPreferences.Editor = mock()
	private val dataSource = SearchDataSourceImpl(sharedPreferences)

	@Test
	fun `saved query EXPECT query`() {
		whenever(sharedPreferences.getString(SearchDataSourceImpl.SEARCH_QUERIES_KEY, null)) doReturn "пуши"

		val actual = dataSource.readSearchQueries()

		assertEquals(listOf("пуши"), actual)
	}

	@Test
	fun `saved lines EXPECT queries`() {
		whenever(sharedPreferences.getString(SearchDataSourceImpl.SEARCH_QUERIES_KEY, null)) doReturn "пуши\nИванов"

		val actual = dataSource.readSearchQueries()

		assertEquals(listOf("пуши", "Иванов"), actual)
	}

	@Test
	fun `missing query EXPECT no query`() {
		whenever(sharedPreferences.getString(SearchDataSourceImpl.SEARCH_QUERIES_KEY, null)) doReturn null

		val actual = dataSource.readSearchQueries()

		assertEquals(emptyList<String>(), actual)
	}

	@Test
	fun `save EXPECT saved query`() {
		whenever(sharedPreferences.edit()) doReturn editor

		dataSource.saveSearchQueries(listOf("пуши"))

		verify(editor).putString(SearchDataSourceImpl.SEARCH_QUERIES_KEY, "пуши")
	}
}