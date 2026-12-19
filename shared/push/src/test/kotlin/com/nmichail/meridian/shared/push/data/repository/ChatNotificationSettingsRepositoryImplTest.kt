package com.nmichail.meridian.shared.push.data.repository

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class ChatNotificationSettingsRepositoryImplTest {

	private companion object {
		const val PREFS = "meridian_chat_notifications"
		const val KEY = "muted"
	}

	private val context: Context = mock()
	private val preferences: SharedPreferences = mock()
	private val editor: SharedPreferences.Editor = mock()
	private val repository by lazy { ChatNotificationSettingsRepositoryImpl(context) }

	@Test
	fun `read enabled EXPECT true by default`() {
		whenever(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)) doReturn preferences
		whenever(preferences.getString(KEY, null)) doReturn null

		val actual = repository.readEnabled("chat-1")

		assertTrue(actual)
	}

	@Test
	fun `save enabled false EXPECT disabled`() = runTest {
		whenever(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)) doReturn preferences
		whenever(preferences.getString(KEY, null)) doReturn null
		whenever(preferences.edit()) doReturn editor
		whenever(editor.putString(eq(KEY), any())) doReturn editor

		repository.saveEnabled("chat-1", enabled = false)
		val actual = repository.readEnabled("chat-1")

		assertFalse(actual)
	}

	@Test
	fun `save enabled true EXPECT enabled`() = runTest {
		whenever(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)) doReturn preferences
		whenever(preferences.getString(KEY, null)) doReturn null
		whenever(preferences.edit()) doReturn editor
		whenever(editor.putString(eq(KEY), any())) doReturn editor

		repository.saveEnabled("chat-1", enabled = false)
		repository.saveEnabled("chat-1", enabled = true)
		val actual = repository.readEnabled("chat-1")

		assertTrue(actual)
	}

	@Test
	fun `observe enabled EXPECT false after mute`() = runTest {
		whenever(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)) doReturn preferences
		whenever(preferences.getString(KEY, null)) doReturn null
		whenever(preferences.edit()) doReturn editor
		whenever(editor.putString(eq(KEY), any())) doReturn editor

		repository.saveEnabled("chat-1", enabled = false)
		val actual = repository.observeEnabled("chat-1").first()

		assertFalse(actual)
	}
}
