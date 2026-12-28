package com.nmichail.meridian.shared.contacts.domain.usecase

import com.nmichail.meridian.shared.contacts.domain.entity.Contact
import com.nmichail.meridian.shared.contacts.domain.repository.ContactRepository
import javax.inject.Inject

class LoadContactsUseCase @Inject constructor(
	private val repository: ContactRepository,
) : suspend () -> List<Contact> by repository::readContacts