package com.nmichail.meridian.features.conversation.presentation.compose.attach

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.nmichail.meridian.features.conversation.presentation.FILE_LIMIT
import java.io.ByteArrayOutputStream
import java.io.InputStream
import kotlinx.coroutines.CancellationException

internal fun Context.readPickedFile(uri: Uri): PickedFile? = try {
	readFile(uri)
} catch (error: CancellationException) {
	throw error
} catch (_: Exception) {
	null
}

private fun Context.readFile(uri: Uri): PickedFile? {
	val name = displayName(uri)
	val resolved = contentResolver.getType(uri).orEmpty().fileType(name)

	if (resolved.isEmpty()) {
		return null
	}

	val image = resolved.startsWith("image/")
	val limit = if (image) PHOTO_READ_LIMIT else FILE_LIMIT
	val size = fileSize(uri)
	if (size != null && size > limit) {
		return PickedFile(name = name, type = resolved, bytes = ByteArray(0))
	}

	val bytes = contentResolver.openInputStream(uri)?.use { stream -> stream.readLimited(limit) } ?: return null

	return PickedFile(name = name, type = resolved, bytes = bytes).prepared()
}

private fun Context.fileSize(uri: Uri): Long? {
	val cursor = try {
		contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
	} catch (_: SecurityException) {
		null
	} ?: return null

	cursor.use { rows ->
		if (!rows.moveToFirst()) {
			return null
		}
		val index = rows.getColumnIndex(OpenableColumns.SIZE)
		if (index < 0 || rows.isNull(index)) {
			return null
		}
		return rows.getLong(index).takeIf { bytes -> bytes > 0L }
	}
}

private fun InputStream.readLimited(limit: Int): ByteArray {
	val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
	val output = ByteArrayOutputStream()
	var total = 0
	while (true) {
		val read = read(buffer)
		if (read <= 0) {
			return if (total == 0) ByteArray(0) else output.toByteArray()
		}
		total += read
		if (total > limit) {
			return ByteArray(0)
		}
		output.write(buffer, 0, read)
	}
}

private fun Context.displayName(uri: Uri): String {
	val cursor = contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)

	cursor?.use { rows ->
		if (rows.moveToFirst()) {
			val index = rows.getColumnIndex(OpenableColumns.DISPLAY_NAME)

			if (index >= 0) {
				return rows.getString(index).orEmpty().ifEmpty { "file" }
			}
		}
	}

	return uri.lastPathSegment ?: "file"
}

private fun String.fileType(name: String): String {
	val mime = substringBefore(';').trim().lowercase().let { mimeType ->
		if (mimeType == "image/jpg") "image/jpeg" else mimeType
	}

	if (mime.accepted()) {
		return mime
	}

	val extension = name.substringAfterLast('.', "").lowercase()

	return extensions[extension].orEmpty()
}

private fun String.accepted(): Boolean = when (this) {
	"image/jpeg", "image/png", "image/heic", "image/heif", "image/webp",
	"application/pdf", "video/mp4", "video/webm", "video/quicktime",
	-> true
	else -> startsWith("audio/")
}

private val extensions = mapOf(
	"jpg" to "image/jpeg",
	"jpeg" to "image/jpeg",
	"png" to "image/png",
	"heic" to "image/heic",
	"heif" to "image/heif",
	"webp" to "image/webp",
	"pdf" to "application/pdf",
	"mp3" to "audio/mpeg",
	"m4a" to "audio/mp4",
	"aac" to "audio/aac",
	"ogg" to "audio/ogg",
	"wav" to "audio/wav",
	"mp4" to "video/mp4",
	"mov" to "video/quicktime",
	"webm" to "video/webm",
)
