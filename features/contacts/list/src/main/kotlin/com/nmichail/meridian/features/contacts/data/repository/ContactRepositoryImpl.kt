package com.nmichail.meridian.features.contacts.data.repository

import com.nmichail.meridian.features.contacts.data.datasource.ContactLocalDataSource
import com.nmichail.meridian.features.contacts.data.mapper.toContacts
import com.nmichail.meridian.features.contacts.domain.entity.Contact
import com.nmichail.meridian.features.contacts.domain.repository.ContactRepository
import javax.inject.Inject

class ContactRepositoryImpl @Inject constructor(
	private val contactLocalDataSource: ContactLocalDataSource,
) : ContactRepository {

	override suspend fun readContacts(): List<Contact> = contactLocalDataSource.readContacts().toContacts()
}