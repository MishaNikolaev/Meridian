package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.core.validation.search.ContainsSearchValidator
import com.nmichail.meridian.features.search.domain.entity.SearchChat
import com.nmichail.meridian.features.search.domain.entity.SearchPerson
import javax.inject.Inject

class FilterSearchChatsUseCase @Inject constructor() {

	operator fun invoke(
		chats: List<SearchChat>,
		persons: List<SearchPerson>,
		query: String,
	): List<SearchChat> {
		val people = persons.associateBy { person -> person.userId }

		return chats.filter { chat ->
			val titled = ContainsSearchValidator.contains(query, chat.title)
			val person = people[chat.personId]
			val named = chat.personId.isNotEmpty() && person != null &&
				(ContainsSearchValidator.contains(query, person.name) ||
					ContainsSearchValidator.contains(query, person.subtitle))
			titled || named
		}
	}
}