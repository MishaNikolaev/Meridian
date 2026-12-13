package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.features.search.domain.entity.SearchChat
import com.nmichail.meridian.features.search.domain.entity.SearchMessage
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FilterSearchMessagesUseCaseTest {

	private val useCase = FilterSearchMessagesUseCase()
	private val chat = SearchChat(
		id = "chat",
		title = "Анна",
		lastMessage = "макет",
		sentAt = null,
		personId = "anna",
		photoId = "",
		corporate = true,
		direct = true,
		fileName = "файл",
	)

	@Test
	fun `last message EXPECT message`() {
		val actual = useCase(listOf(chat), "макет")

		assertEquals(
			listOf(
				SearchMessage(
					chatId = "chat",
					title = "Анна",
					text = "макет",
					sentAt = null,
					personId = "anna",
					corporate = true,
					direct = true,
				),
			),
			actual,
		)
	}
}