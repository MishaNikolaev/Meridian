package com.nmichail.meridian.component.photopicker.data.datasource

import android.content.Context
import android.content.SharedPreferences
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

interface PhotoLocalDataSource {

	fun readPersonPhoto(userId: String): String

	fun readChatPhoto(chatId: String): String

	fun savePersonPhoto(userId: String, photoId: String)

	fun saveChatPhoto(chatId: String, photoId: String)
}

internal class PhotoLocalDataSourceImpl(
	context: Context,
) : PhotoLocalDataSource {

	private companion object {
		const val PREFERENCES = "meridian"
		const val PERSON_PHOTOS = "person_photos"
		const val CHAT_PHOTOS = "chat_photos"
		val writeLock = ReentrantLock()
	}

	private val preferences: SharedPreferences =
		context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

	override fun readPersonPhoto(userId: String): String = readPhotos(PERSON_PHOTOS)[userId].orEmpty()

	override fun readChatPhoto(chatId: String): String = readPhotos(CHAT_PHOTOS)[chatId].orEmpty()

	override fun savePersonPhoto(userId: String, photoId: String) {
		savePhoto(PERSON_PHOTOS, userId, photoId)
	}

	override fun saveChatPhoto(chatId: String, photoId: String) {
		savePhoto(CHAT_PHOTOS, chatId, photoId)
	}

	private fun savePhoto(key: String, id: String, photoId: String) {
		if (id.isEmpty() || photoId.isEmpty()) {
			return
		}

		writeLock.withLock {
			val photos = readPhotos(key)
			if (photos[id] == photoId) {
				return@withLock
			}

			val updated = photos + (id to photoId)
			val saved = updated.entries.joinToString(separator = "\n") { (entryId, photo) -> "$entryId $photo" }
			preferences.edit().putString(key, saved).apply()
		}
	}

	private fun readPhotos(key: String): Map<String, String> {
		val photos = preferences.getString(key, "").orEmpty()
		if (photos.isEmpty()) {
			return emptyMap()
		}

		return photos.lineSequence().mapNotNull { line ->
			val parts = line.split(" ", limit = 2)

			if (parts.size < 2 || parts[1].isEmpty()) {
				null
			} else {
				parts[0] to parts[1]
			}
		}.toMap()
	}
}