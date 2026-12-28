package com.nmichail.meridian.shared.contacts.domain.repository

import com.nmichail.meridian.shared.contacts.domain.entity.Contact

interface ContactRepository {

	suspend fun readContacts(): List<Contact>
}