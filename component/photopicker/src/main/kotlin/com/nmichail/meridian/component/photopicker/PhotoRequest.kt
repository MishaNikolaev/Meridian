package com.nmichail.meridian.component.photopicker

import android.content.Context
import coil3.request.ImageRequest
import coil3.size.Size
import com.nmichail.meridian.core.network.config.NetworkConfig

fun photoRequest(context: Context, photoId: String, pixels: Int): ImageRequest {
	val url = photoUrl(context, photoId)
	return ImageRequest.Builder(context)
		.data(url)
		.size(pixels)
		.diskCacheKey("$url:$pixels")
		.memoryCacheKey("$url:$pixels")
		.build()
}

fun fullPhotoRequest(context: Context, photoId: String): ImageRequest {
	val url = photoUrl(context, photoId)
	return ImageRequest.Builder(context)
		.data(url)
		.size(Size.ORIGINAL)
		.diskCacheKey("$url:full")
		.memoryCacheKey("$url:full")
		.build()
}

fun photoUrl(context: Context, photoId: String): String =
	photoUrl(NetworkConfig(context.applicationContext), photoId)

internal fun photoUrl(config: NetworkConfig, photoId: String): String =
	if (photoId.isEmpty()) "" else "${config.baseUrl}api/gateway/media/$photoId"
