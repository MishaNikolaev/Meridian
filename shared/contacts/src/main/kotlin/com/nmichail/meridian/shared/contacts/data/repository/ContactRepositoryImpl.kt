package com.nmichail.meridian.shared.contacts.data.repository

import com.nmichail.meridian.shared.contacts.data.datasource.ContactLocalDataSource
import com.nmichail.meridian.shared.contacts.data.mapper.toContacts
import com.nmichail.meridian.shared.contacts.domain.entity.Contact
import com.nmichail.meridian.shared.contacts.domain.repository.ContactRepository
import javax.inject.Inject

class ContactRepositoryImpl @Inject constructor(
	private val contactLocalDataSource: ContactLocalDataSource,
) : ContactRepository {

	override suspend fun readContacts(): List<Contact> = contactLocalDataSource.readContacts().toContacts()
}