package com.nmichail.meridian.features.contacts.domain.usecase

import com.nmichail.meridian.features.contacts.domain.entity.Contact
import com.nmichail.meridian.features.contacts.domain.repository.ContactRepository
import javax.inject.Inject

class LoadContactsUseCase @Inject constructor(
	private val repository: ContactRepository,
) : suspend () -> List<Contact> by repository::readContacts