package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.features.search.domain.repository.SearchRepository
import javax.inject.Inject

class RememberRecentQueryUseCase @Inject constructor(
	private val repository: SearchRepository,
) {

	private companion object {

		const val LIMIT = 8
	}

	operator fun invoke(query: String) {
		val trim = query.trim()
		if (trim.isEmpty()) {
			return
		}

		val queries = listOf(trim) + repository.readSearchQueries().filter { saved -> saved != trim }
		repository.saveSearchQueries(queries.take(LIMIT))
	}
}