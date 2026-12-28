package com.nmichail.meridian.shared.chat.domain.repository

import com.nmichail.meridian.shared.chat.domain.entity.CatalogChannel
import com.nmichail.meridian.shared.chat.domain.entity.Chat
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson
import com.nmichail.meridian.shared.chat.domain.entity.ChatProfile
import com.nmichail.meridian.shared.chat.domain.entity.ChatThread
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.entity.CreatedChat
import com.nmichail.meridian.shared.chat.domain.entity.PersonStatus
import com.nmichail.meridian.shared.chat.domain.entity.Poll
import com.nmichail.meridian.shared.chat.domain.entity.PollEnd
import com.nmichail.meridian.shared.chat.domain.entity.Vote

@Suppress("TooManyFunctions")
interface ChatRepository {
	suspend fun loadChats(): List<Chat>

	suspend fun loadCatalog(): List<CatalogChannel>

	suspend fun joinCatalog(chatId: String): Chat

	suspend fun readChats(): List<Chat>?

	fun readCachedMessages(chatId: String): ChatThread?

	suspend fun readSelfUsername(chatId: String): String

	suspend fun saveChats(chats: List<Chat>)

	suspend fun readChat(chatId: String): Chat

	suspend fun readProfile(chatId: String): ChatProfile

	suspend fun searchPeople(query: String): List<ChatPerson>

	suspend fun readPeerDeviceIds(chatId: String): List<String>

	suspend fun createChat(type: ChatType, title: String, usernames: List<String>): CreatedChat

	suspend fun findPerson(username: String): ChatPerson

	suspend fun loadStatus(userId: String): PersonStatus

	suspend fun loadMessages(chatId: String): ChatThread

	suspend fun sendPoll(chatId: String, threadRoot: String, poll: Poll)

	suspend fun sendVote(chatId: String, vote: Vote)

	suspend fun sendPollEnd(chatId: String, end: PollEnd)

	suspend fun sendMessage(
		chatId: String,
		text: String,
		replyAuthor: String,
		replyText: String,
		threadRoot: String,
		fileId: String,
		fileName: String,
		fileType: String,
		photoId: List<String>,
		forwardFrom: String,
		forwardPhotoId: String,
		pushPreview: String?,
	)

	suspend fun markRead(messageId: String)

	suspend fun deleteMessage(messageId: String)
}