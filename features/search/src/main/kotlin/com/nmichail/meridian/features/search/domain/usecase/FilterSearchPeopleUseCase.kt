package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.core.validation.search.ContainsSearchValidator
import com.nmichail.meridian.shared.contacts.domain.entity.Contact
import javax.inject.Inject

class FilterSearchPeopleUseCase @Inject constructor() {

	operator fun invoke(
		persons: List<Contact>,
		query: String,
	): List<Contact> = persons.filter { person ->
		ContainsSearchValidator.contains(query, person.name) ||
			ContainsSearchValidator.contains(query, person.subtitle)
	}
}