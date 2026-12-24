package com.nmichail.meridian.shared.push.data.repository

import com.nmichail.meridian.shared.push.data.datasource.NotificationFeedDataSource
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.entity.NotificationKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NotificationFeedRepositoryImplTest {

	private val dataSource = MemoryNotificationFeedDataSource()
	private val repository = NotificationFeedRepositoryImpl(dataSource)

	private fun event(
		id: String,
		kind: NotificationKind = NotificationKind.MESSAGE,
		messageId: String = "",
		callId: String = "",
		body: String = "body",
		createdAt: Long,
		chatId: String = "chat",
		photoId: String = "",
	) = NotificationEvent(
		id = id,
		kind = kind,
		title = "title",
		body = body,
		chatId = chatId,
		messageId = messageId,
		threadRoot = "",
		callId = callId,
		personId = "",
		chatTitle = "title",
		corporate = false,
		video = false,
		photoId = photoId,
		createdAt = createdAt,
		read = false,
	)

	@Test
	fun `append two events EXPECT newest first`() = runTest {
		repository.append(event(id = "1", messageId = "m1", createdAt = 1))
		repository.append(event(id = "2", messageId = "m2", createdAt = 2))
		val actual = repository.observe().first().map { item -> item.id }

		assertEquals(listOf("2", "1"), actual)
	}

	@Test
	fun `append same message id EXPECT one item`() = runTest {
		repository.append(event(id = "1", messageId = "m1", body = "a", createdAt = 1))
		repository.append(event(id = "2", messageId = "m1", body = "b", createdAt = 2))
		val actual = repository.observe().first().size

		assertEquals(1, actual)
	}

	@Test
	fun `append same message id EXPECT original id`() = runTest {
		repository.append(event(id = "1", messageId = "m1", body = "a", createdAt = 1))
		repository.append(event(id = "2", messageId = "m1", body = "b", createdAt = 2))
		val actual = repository.observe().first().single().id

		assertEquals("1", actual)
	}

	@Test
	fun `append same message id EXPECT updated body`() = runTest {
		repository.append(event(id = "1", messageId = "m1", body = "a", createdAt = 1))
		repository.append(event(id = "2", messageId = "m1", body = "b", createdAt = 2))
		val actual = repository.observe().first().single().body

		assertEquals("b", actual)
	}

	@Test
	fun `append same message id EXPECT unread`() = runTest {
		repository.append(event(id = "1", messageId = "m1", body = "a", createdAt = 1))
		repository.append(event(id = "2", messageId = "m1", body = "b", createdAt = 2))
		val actual = repository.observe().first().single().read

		assertEquals(false, actual)
	}

	@Test
	fun `append missed after call EXPECT one item`() = runTest {
		repository.append(event(id = "1", callId = "c1", kind = NotificationKind.CALL, createdAt = 1))
		repository.append(event(id = "2", callId = "c1", kind = NotificationKind.MISSED, createdAt = 2))
		val actual = repository.observe().first().size

		assertEquals(1, actual)
	}

	@Test
	fun `append missed after call EXPECT missed kind`() = runTest {
		repository.append(event(id = "1", callId = "c1", kind = NotificationKind.CALL, createdAt = 1))
		repository.append(event(id = "2", callId = "c1", kind = NotificationKind.MISSED, createdAt = 2))
		val actual = repository.observe().first().single().kind

		assertEquals(NotificationKind.MISSED, actual)
	}

	@Test
	fun `mark all read EXPECT zero unread`() = runTest {
		repository.append(event(id = "1", messageId = "m1", createdAt = 1))
		repository.markAllRead()
		val actual = repository.observeUnreadCount().first()

		assertEquals(0, actual)
	}

	@Test
	fun `append code review bot notification EXPECT bot avatar id`() = runTest {
		repository.append(event(id = "1", messageId = "m1", createdAt = 1, chatId = "bot:review"))
		val actual = repository.observe().first().single().photoId

		assertEquals("bot:review", actual)
	}

	@Test
	fun `append code review bot notification EXPECT avatar id stored`() = runTest {
		repository.append(event(id = "1", messageId = "m1", createdAt = 1, chatId = "bot:review"))

		assertEquals("bot:review", dataSource.loadNotificationFeed().single().photoId)
	}

	@Test
	fun `append atlassian bot notification EXPECT bot avatar id`() = runTest {
		repository.append(event(id = "1", messageId = "m1", createdAt = 1, chatId = "bot:jira"))
		val actual = repository.observe().first().single().photoId

		assertEquals("bot:jira", actual)
	}

	@Test
	fun `append vacation bot notification EXPECT bot avatar id`() = runTest {
		repository.append(event(id = "1", messageId = "m1", createdAt = 1, chatId = "bot:vacation"))
		val actual = repository.observe().first().single().photoId

		assertEquals("bot:vacation", actual)
	}

	@Test
	fun `append conference bot notification EXPECT bot avatar id`() = runTest {
		repository.append(event(id = "1", messageId = "m1", createdAt = 1, chatId = "bot:conference"))
		val actual = repository.observe().first().single().photoId

		assertEquals("bot:conference", actual)
	}
}

private class MemoryNotificationFeedDataSource : NotificationFeedDataSource {

	private var items: List<NotificationEvent> = emptyList()

	override fun loadNotificationFeed(): List<NotificationEvent> = items

	override fun saveNotificationFeed(items: List<NotificationEvent>) {
		this.items = items
	}
}
