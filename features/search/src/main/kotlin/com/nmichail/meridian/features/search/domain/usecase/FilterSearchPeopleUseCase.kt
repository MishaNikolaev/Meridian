package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.core.validation.search.ContainsSearchValidator
import com.nmichail.meridian.features.search.domain.entity.SearchPerson
import javax.inject.Inject

class FilterSearchPeopleUseCase @Inject constructor() {

	operator fun invoke(
		persons: List<SearchPerson>,
		query: String,
	): List<SearchPerson> = persons.filter { person ->
		ContainsSearchValidator.contains(query, person.name) ||
			ContainsSearchValidator.contains(query, person.subtitle)
	}
}