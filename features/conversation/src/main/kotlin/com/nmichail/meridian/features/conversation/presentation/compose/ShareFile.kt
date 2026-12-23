package com.nmichail.meridian.features.conversation.presentation.compose

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.nmichail.meridian.shared.chat.presentation.mediaType
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal suspend fun Context.shareFile(name: String, type: String, bytes: ByteArray) {
	val file = withContext(Dispatchers.IO) {
		val folder = File(cacheDir, "files").apply { mkdirs() }
		File(folder, name.cacheName()).apply {
			writeBytes(bytes)
		}
	}
	val uri = FileProvider.getUriForFile(this, "$packageName.files", file)
	val mime = type.mediaType().ifEmpty { "application/octet-stream" }
	val view = Intent(Intent.ACTION_VIEW).apply {
		setDataAndType(uri, mime)
		clipData = ClipData.newRawUri(file.name, uri)
		addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
	}

	try {
		startActivity(view)
	} catch (_: ActivityNotFoundException) {
		startActivity(Intent.createChooser(view, file.name))
	} catch (_: Exception) {
		Unit
	}
}

private fun String.cacheName(): String {
	val cleaned = substringAfterLast('/').substringAfterLast('\\').replace('\u0000', '_')
	return cleaned.ifBlank { "file" }
}
