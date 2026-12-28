package com.nmichail.meridian.shared.group.data.repository

import com.nmichail.meridian.component.photopicker.data.datasource.PhotoLocalDataSource
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson
import com.nmichail.meridian.shared.chat.domain.entity.ChatProfile
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import com.nmichail.meridian.shared.group.data.api.GroupApi
import com.nmichail.meridian.testutils.TestCoroutineExtension
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class GroupRepositoryImplTest {
	private val chatRepository: ChatRepository = mock()
	private val groupApi: GroupApi = mock()
	private val photoLocalDataSource: PhotoLocalDataSource = mock()
	private val repository = GroupRepositoryImpl(
		chatRepository,
		groupApi,
		photoLocalDataSource,
	)
	private val profile = ChatProfile(
		title = "Группа",
		description = "",
		owner = "Анна",
		members = listOf(
			ChatPerson(
				userId = "self",
				username = "anna",
				displayName = "Анна",
				role = "owner",
				photoId = "photo-1",
			),
		),
		selfId = "self",
		photoId = "",
		type = ChatType.GROUP,
	)

	@Test
	fun `read chat EXPECT profile title and cached member photo`() = runTest {
		whenever(chatRepository.readProfile("chat-1")) doReturn profile

		val actual = repository.readChat("chat-1")

		assertEquals(profile, actual)
	}

	@Test
	fun `leave chat EXPECT chat removed`() = runTest {
		val chat: Chat = mock { on { id } doReturn "chat-1" }
		whenever(chatRepository.readChats()) doReturn listOf(chat)

		repository.leaveChat("chat-1")

		verify(chatRepository).saveChats(emptyList())
	}
}
