package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.features.search.domain.entity.SearchMessage
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FilterSearchMessagesUseCaseTest {

	private val useCase = FilterSearchMessagesUseCase()
	private val chat = Chat(
		id = "chat",
		type = ChatType.DIRECT,
		title = "Анна",
		preview = "макет",
		fileId = "",
		fileName = "файл",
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