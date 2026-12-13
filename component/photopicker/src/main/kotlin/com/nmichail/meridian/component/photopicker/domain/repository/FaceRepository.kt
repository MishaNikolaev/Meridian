package com.nmichail.meridian.component.photopicker.domain.repository

import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto

interface FaceRepository {

	suspend fun loadPersonFace(userId: String): PersonPhoto

	suspend fun ensurePersonPhoto(userId: String): String

	fun savePersonPhoto(userId: String, photoId: String)

	fun saveChatPhoto(chatId: String, photoId: String)

	fun readChatPhoto(chatId: String): String
}