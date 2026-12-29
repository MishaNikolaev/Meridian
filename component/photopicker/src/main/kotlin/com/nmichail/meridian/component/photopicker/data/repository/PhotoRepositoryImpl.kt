package com.nmichail.meridian.component.photopicker.data.repository

import com.nmichail.meridian.component.photopicker.data.api.PhotoApi
import com.nmichail.meridian.component.photopicker.data.datasource.PhotoLocalDataSource
import com.nmichail.meridian.component.photopicker.data.photoUpload
import com.nmichail.meridian.component.photopicker.data.dto.AvatarBody
import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.component.photopicker.domain.repository.PhotoRepository
import com.nmichail.meridian.component.photopicker.photoUrl
import com.nmichail.meridian.core.network.config.NetworkConfig
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsBytes
import kotlinx.coroutines.CancellationException

internal class PhotoRepositoryImpl(
	private val api: PhotoApi,
	private val client: HttpClient,
	private val photoLocalDataSource: PhotoLocalDataSource,
	private val networkConfig: NetworkConfig,
) : PhotoRepository {
	override suspend fun installPhoto(bytes: ByteArray, contentType: String): String {
		val photoId = uploadPhoto(bytes, contentType)
		val saved = api.saveAvatar(AvatarBody(photoId = photoId))

		return saved.photoId ?: photoId
	}

	override suspend fun uploadPhoto(bytes: ByteArray, contentType: String): String =
		api.upload(photoUpload(bytes, contentType)).id

	override suspend fun downloadPhoto(id: String): ByteArray = client.get(photoUrl(networkConfig, id)).bodyAsBytes()

	override suspend fun loadPhoto(userId: String): PersonPhoto? {
		val saved = photoLocalDataSource.readPersonPhoto(userId)

		return try {
			val card = api.loadPublicPhoto(userId)
			val photoId = card.photoId.orEmpty().ifEmpty { saved }

			if (photoId.isNotEmpty()) {
				photoLocalDataSource.savePersonPhoto(userId = userId, photoId = photoId)
			}

			PersonPhoto(
				name = card.displayName,
				photoId = photoId,
			)
		} catch (exception: CancellationException) {
			throw exception
		} catch (_: Exception) {
			saved.takeIf { photoId -> photoId.isNotEmpty() }?.let { photoId ->
				PersonPhoto(name = "", photoId = photoId)
			}
		}
	}
}
