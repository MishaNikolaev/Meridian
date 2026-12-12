package com.nmichail.meridian.features.search.data.datasource

import android.content.SharedPreferences
import androidx.core.content.edit
import javax.inject.Inject

interface SearchDataSource {

	fun readSearchQueries(): List<String>

	fun saveSearchQueries(queries: List<String>)
}

class SearchDataSourceImpl @Inject constructor(
	private val sharedPreferences: SharedPreferences,
) : SearchDataSource {

	companion object {

		const val SEARCH_PREFERENCES = "meridian"
		const val SEARCH_QUERIES_KEY = "search_recent"
	}

	override fun readSearchQueries(): List<String> {
		val saved = sharedPreferences.getString(SEARCH_QUERIES_KEY, null).orEmpty()
		return saved.split("\n").filter { query -> query.isNotEmpty() }
	}

	override fun saveSearchQueries(queries: List<String>) {
		sharedPreferences.edit { putString(SEARCH_QUERIES_KEY, queries.joinToString("\n")) }
	}
}