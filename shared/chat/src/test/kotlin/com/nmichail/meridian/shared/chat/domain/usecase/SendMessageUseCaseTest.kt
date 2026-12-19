package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

@ExtendWith(TestCoroutineExtension::class)
class SendMessageUseCaseTest {

	private val repository: ChatRepository = mock()
	private val useCase = SendMessageUseCase(repository)

	@Test
	fun `invoke EXPECT sent message`() = runTest {
		useCase(
			chatId = "1",
			text = "привет",
			replyAuthor = "",
			replyText = "",
			threadRoot = "",
			fileId = "",
			fileName = "",
			fileType = "",
			photoId = emptyList(),
			forwardFrom = "",
			forwardPhotoId = "",
			pushPreview = "привет",
		)

		verify(repository).sendMessage(
			chatId = "1",
			text = "привет",
			replyAuthor = "",
			replyText = "",
			threadRoot = "",
			fileId = "",
			fileName = "",
			fileType = "",
			photoId = emptyList(),
			forwardFrom = "",
			forwardPhotoId = "",
			pushPreview = "привет",
		)
	}
}