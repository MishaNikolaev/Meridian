package com.nmichail.meridian.features.contacts.domain.repository

import com.nmichail.meridian.features.contacts.domain.entity.Contact

interface ContactRepository {

	suspend fun readContacts(): List<Contact>
}