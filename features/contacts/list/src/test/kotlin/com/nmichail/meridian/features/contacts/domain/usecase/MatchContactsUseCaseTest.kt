package com.nmichail.meridian.features.contacts.domain.usecase

import com.nmichail.meridian.features.contacts.domain.entity.Contact
import com.nmichail.meridian.shared.organization.domain.entity.OrganizationMember
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class MatchContactsUseCaseTest {

	private val useCase = MatchContactsUseCase()
	private val userBook = Contact(
		id = "book",
		name = "user person",
		company = "company",
		title = "title",
		userId = "",
		subtitle = "",
		corporate = false,
		photo = "photo",
		phone = "phone",
	)
	private val personBook = Contact(
		id = "person",
		name = "person",
		company = "company",
		title = "title",
		userId = "",
		subtitle = "",
		corporate = false,
		photo = "",
		phone = "",
	)
	private val yoBook = Contact(
		id = "book",
		name = "user ё",
		company = "",
		title = "title",
		userId = "",
		subtitle = "",
		corporate = false,
		photo = "photo",
		phone = "phone",
	)
	private val userMember = OrganizationMember(
		userId = "user",
		username = "user",
		displayName = "person user name",
		photoId = "",
	)
	private val yoMember = OrganizationMember(
		userId = "user",
		username = "user",
		displayName = "user е",
		photoId = "",
	)
	private val userCorporate = Contact(
		id = "user",
		name = "person user name",
		company = "",
		title = "",
		userId = "user",
		subtitle = "",
		corporate = true,
		photo = "photo",
		phone = "phone",
	)
	private val userAlone = Contact(
		id = "user",
		name = "person user name",
		company = "",
		title = "",
		userId = "user",
		subtitle = "",
		corporate = true,
		photo = "",
		phone = "",
	)
	private val yoCorporate = Contact(
		id = "user",
		name = "user е",
		company = "",
		title = "",
		userId = "user",
		subtitle = "",
		corporate = true,
		photo = "photo",
		phone = "phone",
	)
	private val personExternal = Contact(
		id = "person",
		name = "person",
		company = "company",
		title = "title",
		userId = "",
		subtitle = "company title",
		corporate = false,
		photo = "",
		phone = "",
	)

	@Test
	fun `phone book EXPECT external contact`() {
		assertEquals(listOf(personExternal), useCase(listOf(personBook), emptyList()))
	}

	@Test
	fun `server member EXPECT corporate contact`() {
		assertEquals(listOf(userAlone), useCase(emptyList(), listOf(userMember)))
	}

	@Test
	fun `saved colleague EXPECT corporate contact`() {
		assertEquals(
			listOf(personExternal, userCorporate),
			useCase(listOf(userBook, personBook), listOf(userMember)),
		)
	}

	@Test
	fun `same display name EXPECT corporate contact`() {
		assertEquals(
			listOf(userCorporate),
			useCase(listOf(userBook.copy(name = "person user name")), listOf(userMember)),
		)
	}

	@Test
	fun `username EXPECT corporate contact`() {
		assertEquals(
			listOf(userCorporate),
			useCase(listOf(userBook.copy(name = "user")), listOf(userMember)),
		)
	}

	@Test
	fun `yo EXPECT corporate contact`() {
		assertEquals(listOf(yoCorporate), useCase(listOf(yoBook), listOf(yoMember)))
	}

	@Test
	fun `single name EXPECT external contact`() {
		assertEquals(
			listOf(personExternal, userAlone),
			useCase(listOf(personBook), listOf(userMember)),
		)
	}
}