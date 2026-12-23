package com.nmichail.meridian.shared.chat.data.datasource

import android.content.Context
import androidx.core.content.edit
import com.nmichail.meridian.component.photopicker.data.datasource.PhotoLocalDataSource
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.core.network.session.SessionRepository
import com.nmichail.meridian.shared.chat.data.mapper.toChat
import com.nmichail.meridian.shared.chat.data.mapper.withPhoto
import com.nmichail.meridian.shared.chat.data.mapper.toRecord
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

interface ChatDataSource {
	suspend fun loadChats(): List<Chat>?

	suspend fun saveChats(chats: List<Chat>)
}

class ChatDataSourceImpl @Inject constructor(
	@ApplicationContext context: Context,
	private val sessionRepository: SessionRepository,
	private val photoLocalDataSource: PhotoLocalDataSource,
) : ChatDataSource {
	private companion object {
		const val CHAT_PREFERENCES = "meridian_chats"
	}

	private val preferences = context.getSharedPreferences(CHAT_PREFERENCES, Context.MODE_PRIVATE)
	private val json = Json { ignoreUnknownKeys = true }

	override suspend fun loadChats(): List<Chat>? {
		val userId = sessionRepository.getUserId().orEmpty()
		val chatsJson = preferences.getString("chats_$userId", null) ?: return null
		val page = try {
			json.decodeFromString<ChatRecords>(chatsJson)
		} catch (_: SerializationException) {
			return null
		}

		return page.items.map { item ->
			item.toChat()?.withPhoto(photoLocalDataSource) ?: return null
		}
	}

	override suspend fun saveChats(chats: List<Chat>) {
		val userId = sessionRepository.getUserId().orEmpty()
		val chatsJson = json.encodeToString(ChatRecords(items = chats.map { chat -> chat.toRecord() }))

		preferences.edit { putString("chats_$userId", chatsJson) }
	}
}
