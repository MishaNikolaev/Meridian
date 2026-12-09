package com.nmichail.meridian.features.contacts.domain.usecase

import com.nmichail.meridian.core.validation.search.MatchSearchNameValidator
import com.nmichail.meridian.core.validation.search.SearchKeyValidator
import com.nmichail.meridian.core.validation.subtitle.SubtitleValidator
import com.nmichail.meridian.features.contacts.domain.entity.Contact
import com.nmichail.meridian.shared.organization.domain.entity.OrganizationMember
import javax.inject.Inject

class MatchContactsUseCase @Inject constructor() {

	operator fun invoke(
		contacts: List<Contact>,
		members: List<OrganizationMember>,
	): List<Contact> {
		val corporate = members.map { member ->
			val book = contacts.firstOrNull { contact ->
				MatchSearchNameValidator.matches(
					name = contact.name,
					displayName = member.displayName,
					username = member.username,
				)
			}

			Contact(
				id = member.userId,
				name = member.displayName.ifBlank { member.username },
				company = "",
				title = "",
				userId = member.userId,
				subtitle = "",
				corporate = true,
				photo = book?.photo.orEmpty(),
				phone = book?.phone.orEmpty(),
			)
		}

		val external = contacts.filter { contact ->
			members.none { member ->
				MatchSearchNameValidator.matches(
					name = contact.name,
					displayName = member.displayName,
					username = member.username,
				)
			}
		}.map { contact ->
			contact.copy(
				userId = "",
				subtitle = SubtitleValidator.of(
					company = contact.company,
					title = contact.title,
					corporate = false,
				),
				corporate = false,
			)
		}
		return (corporate + external).sortedBy { contact -> SearchKeyValidator.of(contact.name) }
	}
}