package com.nmichail.meridian.features.conversation.presentation.compose.attach

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import com.nmichail.meridian.features.conversation.presentation.FILE_LIMIT
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer

private const val JPEG_QUALITY = 95
private const val MAX_EDGE = 4096
private const val SAMPLE = 2
internal const val PHOTO_READ_LIMIT = 80 * 1024 * 1024

internal fun PickedFile.prepared(): PickedFile? {
	if (!type.startsWith("image/")) {
		return this
	}
	if (keepsOriginal()) {
		return this
	}
	val jpeg = bytes.asJpeg() ?: return null
	return copy(
		name = name.jpegName(),
		type = "image/jpeg",
		bytes = jpeg,
	)
}

private fun PickedFile.keepsOriginal(): Boolean {
	val ready = type == "image/jpeg" || type == "image/png"
	if (!ready || bytes.size > FILE_LIMIT) {
		return false
	}
	val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
	BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
	return maxOf(bounds.outWidth, bounds.outHeight) in 1..MAX_EDGE
}

private fun ByteArray.asJpeg(): ByteArray? {
	val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
		decodeModern()
	} else {
		decodeLegacy()
	} ?: return null
	return try {
		bitmap.jpegUnderLimit()
	} finally {
		bitmap.recycle()
	}
}

private fun ByteArray.decodeModern(): Bitmap? {
	return try {
		val source = ImageDecoder.createSource(ByteBuffer.wrap(this))
		ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
			decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
			val edge = maxOf(info.size.width, info.size.height)
			if (edge > MAX_EDGE) {
				val scale = MAX_EDGE.toFloat() / edge.toFloat()
				decoder.setTargetSize(
					(info.size.width * scale).toInt().coerceAtLeast(1),
					(info.size.height * scale).toInt().coerceAtLeast(1),
				)
			}
		}
	} catch (_: Exception) {
		decodeLegacy()
	}
}

private fun ByteArray.decodeLegacy(): Bitmap? {
	val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
	BitmapFactory.decodeByteArray(this, 0, size, bounds)
	val options = BitmapFactory.Options().apply {
		inSampleSize = sample(bounds.outWidth, bounds.outHeight)
	}
	val decoded = BitmapFactory.decodeByteArray(this, 0, size, options) ?: return null
	val edge = maxOf(decoded.width, decoded.height)
	if (edge <= MAX_EDGE) {
		return decoded
	}
	val scale = MAX_EDGE.toFloat() / edge.toFloat()
	val scaled = Bitmap.createScaledBitmap(
		decoded,
		(decoded.width * scale).toInt().coerceAtLeast(1),
		(decoded.height * scale).toInt().coerceAtLeast(1),
		true,
	)
	if (scaled !== decoded) {
		decoded.recycle()
	}
	return scaled
}

private fun sample(width: Int, height: Int): Int {
	var size = 1
	var edge = maxOf(width, height)
	while (edge / SAMPLE >= MAX_EDGE) {
		edge /= SAMPLE
		size *= SAMPLE
	}
	return size
}

@Suppress("MagicNumber")
private fun Bitmap.jpegUnderLimit(): ByteArray? {
	var quality = JPEG_QUALITY
	while (quality >= 80) {
		val output = ByteArrayOutputStream()
		val written = compress(Bitmap.CompressFormat.JPEG, quality, output)
		val encoded = if (written) output.toByteArray() else null
		if (encoded != null && encoded.size <= FILE_LIMIT) {
			return encoded
		}
		quality -= 5
	}
	return null
}

private fun String.jpegName(): String {
	val base = substringBeforeLast('.', this).ifBlank { "photo" }
	return "$base.jpg"
}