package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.features.search.domain.repository.SearchRepository
import javax.inject.Inject

class ReadRecentQueriesUseCase @Inject constructor(
	private val repository: SearchRepository,
) {

	operator fun invoke(): List<String> = repository.readSearchQueries()
}