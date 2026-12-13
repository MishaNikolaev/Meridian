package com.nmichail.meridian.component.photopicker.data.repository

import com.nmichail.meridian.component.photopicker.data.api.PhotoApi
import com.nmichail.meridian.component.photopicker.data.datasource.PhotoLocalDataSource
import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.component.photopicker.domain.repository.FaceRepository
import kotlinx.coroutines.CancellationException

internal class FaceRepositoryImpl(
	private val api: PhotoApi,
	private val photoLocalDataSource: PhotoLocalDataSource,
) : FaceRepository {

	override suspend fun loadPersonFace(userId: String): PersonPhoto {
		if (userId.isEmpty()) {
			return PersonPhoto(name = "", photoId = "")
		}

		val saved = photoLocalDataSource.readPersonPhoto(userId)

		return try {
			val card = api.loadPublicPhoto(userId)
			val photoId = card.photoId.orEmpty().ifEmpty { saved }

			if (photoId.isNotEmpty()) {
				photoLocalDataSource.savePersonPhoto(userId = userId, photoId = photoId)
			}

			PersonPhoto(name = card.displayName, photoId = photoId)
		} catch (error: CancellationException) {
			throw error
		} catch (_: Exception) {
			PersonPhoto(name = "", photoId = saved)
		}
	}

	override suspend fun ensurePersonPhoto(userId: String): String = loadPersonFace(userId).photoId

	override fun savePersonPhoto(userId: String, photoId: String) {
		photoLocalDataSource.savePersonPhoto(userId = userId, photoId = photoId)
	}

	override fun saveChatPhoto(chatId: String, photoId: String) {
		photoLocalDataSource.saveChatPhoto(chatId = chatId, photoId = photoId)
	}

	override fun readChatPhoto(chatId: String): String = photoLocalDataSource.readChatPhoto(chatId)
}