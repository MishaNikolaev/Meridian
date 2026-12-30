package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.features.search.domain.entity.SearchFile
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FilterSearchFilesUseCaseTest {

	private val useCase = FilterSearchFilesUseCase()
	private val chat = Chat(
		id = "chat",
		type = ChatType.DIRECT,
		title = "Анна",
		preview = "макбук",
		fileId = "",
		fileName = "макбук.pdf",
		fileType = "",
		sentAt = null,
		unread = 0,
		corporate = true,
		mentioned = false,
		personId = "anna",
		discussionRoot = null,
		discussionText = null,
		discussionComment = null,
		discussionSentAt = null,
		photoId = "",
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