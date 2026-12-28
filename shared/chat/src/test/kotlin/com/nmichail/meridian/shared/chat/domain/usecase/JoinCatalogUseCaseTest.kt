package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class JoinCatalogUseCaseTest {

	private val repository: ChatRepository = mock()
	private val useCase = JoinCatalogUseCase(repository)
	private val chat = Chat(
		id = "c1000001-0001-4000-8000-000000000001",
		type = ChatType.CHANNEL,
		title = "Информационный канал",
		preview = "",
		fileId = "",
		fileName = "",
		fileType = "",
		sentAt = null,
		unread = 0,
		corporate = true,
		mentioned = false,
		personId = null,
		discussionRoot = null,
		discussionText = null,
		discussionComment = null,
		discussionSentAt = null,
		photoId = "",
	)

	@Test
	fun `invoke EXPECT joined chat`() = runTest {
		whenever(repository.joinCatalog(chat.id)) doReturn chat

		val actual = useCase(chat.id)

		assertEquals(chat, actual)
	}
}