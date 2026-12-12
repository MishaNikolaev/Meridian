package com.nmichail.meridian.features.search.data.repository

import com.nmichail.meridian.features.search.data.datasource.SearchDataSource
import com.nmichail.meridian.features.search.domain.repository.SearchRepository
import javax.inject.Inject

class SearchRepositoryImpl @Inject constructor(
	private val dataSource: SearchDataSource,
) : SearchRepository {

	override fun readSearchQueries(): List<String> = dataSource.readSearchQueries()

	override fun saveSearchQueries(queries: List<String>) {
		dataSource.saveSearchQueries(queries)
	}
}