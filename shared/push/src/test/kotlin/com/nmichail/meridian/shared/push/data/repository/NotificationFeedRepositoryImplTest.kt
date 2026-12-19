package com.nmichail.meridian.shared.push.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.entity.NotificationKind
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class NotificationFeedRepositoryImplTest {

	private companion object {
		const val PREFS = "meridian_notifications"
		const val KEY = "feed"
	}

	private val context: Context = mock()
	private val preferences: SharedPreferences = mock()
	private val editor: SharedPreferences.Editor = mock()
	private val repository by lazy { NotificationFeedRepositoryImpl(context) }

	private fun event(
		id: String,
		kind: NotificationKind = NotificationKind.MESSAGE,
		messageId: String = "",
		callId: String = "",
		body: String = "body",
		createdAt: Long,
	) = NotificationEvent(
		id = id,
		kind = kind,
		title = "title",
		body = body,
		chatId = "chat",
		messageId = messageId,
		threadRoot = "",
		callId = callId,
		personId = "",
		chatTitle = "title",
		corporate = false,
		video = false,
		photoId = "",
		createdAt = createdAt,
		read = false,
	)

	@Test
	fun `append two events EXPECT newest first`() = runTest {
		whenever(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)) doReturn preferences
		whenever(preferences.getString(KEY, null)) doReturn null
		whenever(preferences.edit()) doReturn editor
		whenever(editor.putString(eq(KEY), any())) doReturn editor

		repository.append(event(id = "1", messageId = "m1", createdAt = 1))
		repository.append(event(id = "2", messageId = "m2", createdAt = 2))
		val actual = repository.observe().first().map { item -> item.id }

		assertEquals(listOf("2", "1"), actual)
	}

	@Test
	fun `append same message id EXPECT one item`() = runTest {
		whenever(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)) doReturn preferences
		whenever(preferences.getString(KEY, null)) doReturn null
		whenever(preferences.edit()) doReturn editor
		whenever(editor.putString(eq(KEY), any())) doReturn editor

		repository.append(event(id = "1", messageId = "m1", body = "a", createdAt = 1))
		repository.append(event(id = "2", messageId = "m1", body = "b", createdAt = 2))
		val actual = repository.observe().first().size

		assertEquals(1, actual)
	}

	@Test
	fun `append same message id EXPECT original id`() = runTest {
		whenever(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)) doReturn preferences
		whenever(preferences.getString(KEY, null)) doReturn null
		whenever(preferences.edit()) doReturn editor
		whenever(editor.putString(eq(KEY), any())) doReturn editor

		repository.append(event(id = "1", messageId = "m1", body = "a", createdAt = 1))
		repository.append(event(id = "2", messageId = "m1", body = "b", createdAt = 2))
		val actual = repository.observe().first().single().id

		assertEquals("1", actual)
	}

	@Test
	fun `append same message id EXPECT updated body`() = runTest {
		whenever(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)) doReturn preferences
		whenever(preferences.getString(KEY, null)) doReturn null
		whenever(preferences.edit()) doReturn editor
		whenever(editor.putString(eq(KEY), any())) doReturn editor

		repository.append(event(id = "1", messageId = "m1", body = "a", createdAt = 1))
		repository.append(event(id = "2", messageId = "m1", body = "b", createdAt = 2))
		val actual = repository.observe().first().single().body

		assertEquals("b", actual)
	}

	@Test
	fun `append same message id EXPECT unread`() = runTest {
		whenever(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)) doReturn preferences
		whenever(preferences.getString(KEY, null)) doReturn null
		whenever(preferences.edit()) doReturn editor
		whenever(editor.putString(eq(KEY), any())) doReturn editor

		repository.append(event(id = "1", messageId = "m1", body = "a", createdAt = 1))
		repository.append(event(id = "2", messageId = "m1", body = "b", createdAt = 2))
		val actual = repository.observe().first().single().read

		assertEquals(false, actual)
	}

	@Test
	fun `append missed after call EXPECT one item`() = runTest {
		whenever(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)) doReturn preferences
		whenever(preferences.getString(KEY, null)) doReturn null
		whenever(preferences.edit()) doReturn editor
		whenever(editor.putString(eq(KEY), any())) doReturn editor

		repository.append(event(id = "1", callId = "c1", kind = NotificationKind.CALL, createdAt = 1))
		repository.append(event(id = "2", callId = "c1", kind = NotificationKind.MISSED, createdAt = 2))
		val actual = repository.observe().first().size

		assertEquals(1, actual)
	}

	@Test
	fun `append missed after call EXPECT missed kind`() = runTest {
		whenever(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)) doReturn preferences
		whenever(preferences.getString(KEY, null)) doReturn null
		whenever(preferences.edit()) doReturn editor
		whenever(editor.putString(eq(KEY), any())) doReturn editor

		repository.append(event(id = "1", callId = "c1", kind = NotificationKind.CALL, createdAt = 1))
		repository.append(event(id = "2", callId = "c1", kind = NotificationKind.MISSED, createdAt = 2))
		val actual = repository.observe().first().single().kind

		assertEquals(NotificationKind.MISSED, actual)
	}

	@Test
	fun `mark all read EXPECT zero unread`() = runTest {
		whenever(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)) doReturn preferences
		whenever(preferences.getString(KEY, null)) doReturn null
		whenever(preferences.edit()) doReturn editor
		whenever(editor.putString(eq(KEY), any())) doReturn editor

		repository.append(event(id = "1", messageId = "m1", createdAt = 1))
		repository.markAllRead()
		val actual = repository.observeUnreadCount().first()

		assertEquals(0, actual)
	}
}