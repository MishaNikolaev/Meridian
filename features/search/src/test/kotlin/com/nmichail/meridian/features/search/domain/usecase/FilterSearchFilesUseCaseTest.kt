package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.features.search.domain.entity.SearchChat
import com.nmichail.meridian.features.search.domain.entity.SearchFile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FilterSearchFilesUseCaseTest {

	private val useCase = FilterSearchFilesUseCase()
	private val chat = SearchChat(
		id = "chat",
		title = "Анна",
		lastMessage = "макбук",
		sentAt = null,
		personId = "anna",
		photoId = "",
		corporate = true,
		direct = true,
		fileName = "макбук.pdf",
	)

	@Test
	fun `file name EXPECT file`() {
		val actual = useCase(listOf(chat), "макбук")

		assertEquals(
			listOf(
				SearchFile(
					chatId = "chat",
					title = "Анна",
					fileName = "макбук.pdf",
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