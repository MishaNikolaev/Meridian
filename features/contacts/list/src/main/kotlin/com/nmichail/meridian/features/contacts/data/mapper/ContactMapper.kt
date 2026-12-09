package com.nmichail.meridian.features.contacts.data.mapper

import com.nmichail.meridian.features.contacts.data.dto.ContactDto
import com.nmichail.meridian.features.contacts.domain.entity.Contact

internal fun List<ContactDto>.toContacts(): List<Contact> = filter { row -> row.id.isNotEmpty() }
	.groupBy { row -> row.id }
	.mapNotNull { (id, rows) -> rows.toContact(id) }

private fun List<ContactDto>.toContact(id: String): Contact? {
	val name = firstNotNullOfOrNull { row -> row.name.takeIf { value -> value.isNotBlank() } } ?: return null
	val organization = lastOrNull { row -> row.organization }
	return Contact(
		id = id,
		name = name,
		company = organization?.company.orEmpty(),
		title = organization?.title.orEmpty(),
		userId = "",
		subtitle = "",
		corporate = false,
		photo = first().photo,
		phone = firstNotNullOfOrNull { row -> row.phone.takeIf { value -> value.isNotBlank() } }.orEmpty(),
	)
}