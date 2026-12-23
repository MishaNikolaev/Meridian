package com.nmichail.meridian.shared.chat.domain.usecase

import android.content.Context
import com.nmichail.meridian.shared.chat.data.datasource.MessageDataSourceImpl
import com.nmichail.meridian.shared.chat.domain.entity.ChatThread
import com.nmichail.meridian.testutils.TestCoroutineExtension
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@ExtendWith(TestCoroutineExtension::class)
class LoadMessagesUseCaseTest {
	private val repository: ChatRepository = mock()
	private val context: Context = mock {
		on { getSharedPreferences(any(), any()) } doReturn mock()
	}
	private val messageDataSource = MessageDataSourceImpl(context)
	private val useCase = LoadMessagesUseCase(repository, messageDataSource)
	private val cached = ReadCachedMessagesUseCase(messageDataSource)
	private val thread = ChatThread(
		lines = emptyList(),
		members = 2,
		readUpTo = null,
		reactions = emptyMap(),
		reactionViewers = emptyMap(),
		people = emptyList(),
		selfName = "",
		description = "",
		photoId = "",
	)

	@Test
	fun `invoke EXPECT chat thread`() = runTest {
		whenever(repository.loadMessages("1")) doReturn thread

		val actual = useCase("1")

		assertEquals(thread, actual)
	}

	@Test
	fun `loaded thread EXPECT remembered`() = runTest {
		whenever(repository.loadMessages("1")) doReturn thread

		useCase("1")

		assertEquals(thread, cached("1"))
	}
}
