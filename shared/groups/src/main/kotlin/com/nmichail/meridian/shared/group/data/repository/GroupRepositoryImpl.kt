package com.nmichail.meridian.shared.group.data.repository

import com.nmichail.meridian.component.photopicker.data.datasource.PhotoLocalDataSource
import com.nmichail.meridian.shared.chat.domain.entity.ChatPerson
import com.nmichail.meridian.shared.chat.domain.entity.ChatProfile
import com.nmichail.meridian.shared.chat.domain.entity.JoinedChat
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import com.nmichail.meridian.shared.group.data.api.GroupApi
import com.nmichail.meridian.shared.group.data.dto.GroupMemberDto
import com.nmichail.meridian.shared.group.data.dto.GroupPatchDto
import com.nmichail.meridian.shared.group.domain.repository.GroupRepository
import javax.inject.Inject

class GroupRepositoryImpl @Inject constructor(
	private val chatRepository: ChatRepository,
	private val groupApi: GroupApi,
	private val photoLocalDataSource: PhotoLocalDataSource,
) : GroupRepository {
	override suspend fun readChat(chatId: String): ChatProfile = chatRepository.readProfile(chatId)

	override suspend fun searchPeople(query: String): List<ChatPerson> = chatRepository.searchPeople(query)

	override suspend fun updateChat(
		chatId: String,
		title: String,
		description: String,
		photoId: String,
	): ChatProfile {
		val chat = groupApi.patchChat(
			chatId = chatId,
			body = GroupPatchDto(
				title = title,
				description = description,
				photoId = photoId.takeIf { id -> id.isNotEmpty() },
			),
		).chat
		val profile = ChatProfile(
			title = chat.title.orEmpty(),
			description = chat.description.orEmpty(),
			owner = "",
			members = emptyList(),
			selfId = "",
			photoId = chat.photoId.orEmpty(),
			type = null,
		)

		if (profile.photoId.isNotEmpty()) {
			photoLocalDataSource.saveChatPhoto(chatId = chatId, photoId = profile.photoId)
		} else if (photoId.isNotEmpty()) {
			photoLocalDataSource.saveChatPhoto(chatId = chatId, photoId = photoId)
		}

		val chats = chatRepository.readChats()

		if (chats != null) {
			chatRepository.saveChats(
				chats.map { item ->
					if (item.id == chatId) {
						item.copy(
							title = profile.title,
							photoId = profile.photoId.ifEmpty { photoId }.ifEmpty { item.photoId },
						)
					} else {
						item
					}
				},
			)
		}

		return profile
	}

	override suspend fun addChat(chatId: String, userId: String) {
		groupApi.addMember(
			chatId = chatId,
			body = GroupMemberDto(userId = userId),
		)
	}

	override suspend fun removeChat(chatId: String, userId: String) {
		groupApi.removeMember(chatId = chatId, userId = userId)
	}

	override suspend fun transferChat(chatId: String, userId: String) {
		groupApi.transfer(
			chatId = chatId,
			body = GroupMemberDto(userId = userId),
		)
	}

	override suspend fun promoteChat(chatId: String, userId: String) {
		groupApi.promote(
			chatId = chatId,
			body = GroupMemberDto(userId = userId),
		)
	}

	override suspend fun leaveChat(chatId: String) {
		groupApi.leave(chatId = chatId)

		val chats = chatRepository.readChats() ?: return

		chatRepository.saveChats(chats.filter { chat -> chat.id != chatId })
	}

	override suspend fun createInvite(chatId: String): String = groupApi.invite(chatId).code

	override suspend fun acceptInvite(code: String): JoinedChat {
		val chat = groupApi.accept(code).chat
		val photo = chat.photoId.orEmpty()

		if (photo.isNotEmpty()) {
			photoLocalDataSource.saveChatPhoto(chatId = chat.chatId, photoId = photo)
		}

		return JoinedChat(
			id = chat.chatId,
			title = chat.title.orEmpty(),
		)
	}
}
