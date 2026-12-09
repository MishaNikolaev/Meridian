package com.nmichail.meridian.features.contacts.domain.usecase

import com.nmichail.meridian.features.contacts.domain.entity.Contact
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FilterContactsUseCaseTest {

	private val useCase = FilterContactsUseCase()
	private val user = Contact(
		id = "user",
		name = "user",
		company = "",
		title = "",
		userId = "user",
		subtitle = "user",
		corporate = true,
		photo = "",
		phone = "",
	)
	private val person = Contact(
		id = "person",
		name = "person",
		company = "",
		title = "",
		userId = "",
		subtitle = "person",
		corporate = false,
		photo = "",
		phone = "",
	)

	@Test
	fun `query EXPECT matching contacts`() {
		val actual = useCase(listOf(user, person), "person")

		assertEquals(listOf(person), actual)
	}

	@Test
	fun `blank query EXPECT all contacts`() {
		val contacts = listOf(user, person)

		assertEquals(contacts, useCase(contacts, "  "))
	}
}