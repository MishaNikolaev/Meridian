package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.shared.contacts.domain.entity.Contact
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FilterSearchPeopleUseCaseTest {

	private val useCase = FilterSearchPeopleUseCase()
	private val person = Contact(
		id = "person",
		name = "Анна",
		company = "",
		title = "",
		userId = "person",
		subtitle = "макбук",
		corporate = true,
		photo = "",
		phone = "",
	)

	@Test
	fun `name EXPECT person`() {
		val actual = useCase(listOf(person), "анна")

		assertEquals(listOf(person), actual)
	}

	@Test
	fun `subtitle EXPECT person`() {
		val actual = useCase(listOf(person), "макбук")

		assertEquals(listOf(person), actual)
	}
}