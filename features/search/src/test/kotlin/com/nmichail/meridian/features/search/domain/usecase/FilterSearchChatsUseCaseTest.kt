package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.features.search.domain.entity.SearchChat
import com.nmichail.meridian.features.search.domain.entity.SearchPerson
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FilterSearchChatsUseCaseTest {

	private val useCase = FilterSearchChatsUseCase()
	private val person = SearchPerson(
		id = "person",
		userId = "anna",
		name = "Анна",
		photo = "",
		subtitle = "",
		corporate = true,
		phone = "",
	)
	private val chat = SearchChat(
		id = "chat",
		title = "макбук",
		lastMessage = "",
		sentAt = null,
		personId = "anna",
		photoId = "",
		corporate = true,
		direct = true,
		fileName = "",
	)

	@Test
	fun `title EXPECT chat`() {
		val actual = useCase(listOf(chat), listOf(person), "макбук")

		assertEquals(listOf(chat), actual)
	}

	@Test
	fun `person name EXPECT chat`() {
		val actual = useCase(listOf(chat), listOf(person), "анна")

		assertEquals(listOf(chat), actual)
	}
}