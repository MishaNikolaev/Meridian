package com.nmichail.meridian.features.contacts.domain.usecase

import com.nmichail.meridian.core.validation.search.ContainsSearchValidator
import com.nmichail.meridian.features.contacts.domain.entity.Contact
import javax.inject.Inject

class FilterContactsUseCase @Inject constructor() {

	operator fun invoke(
		contacts: List<Contact>,
		query: String,
	): List<Contact> = contacts.filter { contact ->
		ContainsSearchValidator.contains(query, contact.name) ||
			ContainsSearchValidator.contains(query, contact.subtitle)
	}
}
