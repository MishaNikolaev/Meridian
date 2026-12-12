package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.features.search.domain.repository.SearchRepository
import javax.inject.Inject

class ForgetRecentQueryUseCase @Inject constructor(
	private val repository: SearchRepository,
) {

	operator fun invoke(query: String) {
		val queries = repository.readSearchQueries().filter { saved -> saved != query }
		repository.saveSearchQueries(queries)
	}
}