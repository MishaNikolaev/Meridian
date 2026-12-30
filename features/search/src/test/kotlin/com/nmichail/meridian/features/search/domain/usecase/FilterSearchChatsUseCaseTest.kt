package com.nmichail.meridian.features.search.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.contacts.domain.entity.Contact
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FilterSearchChatsUseCaseTest {

	private val useCase = FilterSearchChatsUseCase()
	private val person = Contact(
		id = "person",
		name = "Анна",
		company = "",
		title = "",
		userId = "anna",
		subtitle = "",
		corporate = true,
		photo = "",
		phone = "",
	)
	private val chat = Chat(
		id = "chat",
		type = ChatType.DIRECT,
		title = "макбук",
		preview = "",
		fileId = "",
		fileName = "",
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