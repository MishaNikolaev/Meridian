package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.features.search.domain.entity.SearchPerson
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FilterSearchPeopleUseCaseTest {

	private val useCase = FilterSearchPeopleUseCase()
	private val person = SearchPerson(
		id = "person",
		userId = "person",
		name = "Анна",
		photo = "",
		subtitle = "макбук",
		corporate = true,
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