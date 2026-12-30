package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.core.validation.search.ContainsSearchValidator
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.contacts.domain.entity.Contact
import javax.inject.Inject

class FilterSearchChatsUseCase @Inject constructor() {

	operator fun invoke(
		chats: List<Chat>,
		persons: List<Contact>,
		query: String,
	): List<Chat> {
		val people = persons.associateBy { person -> person.userId }

		return chats.filter { chat ->
			val titled = ContainsSearchValidator.contains(query, chat.title)
			val personId = chat.personId.orEmpty()
			val person = people[personId]
			val named = personId.isNotEmpty() && person != null &&
				(ContainsSearchValidator.contains(query, person.name) ||
					ContainsSearchValidator.contains(query, person.subtitle))
			titled || named
		}
	}
}