package com.nmichail.meridian.features.groups.info.presentation.file

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.nmichail.meridian.shared.chat.presentation.mediaType
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun Context.openSaved(name: String, type: String, bytes: ByteArray) {
	val saved = withContext(Dispatchers.IO) {
		val folder = File(cacheDir, "files").apply { mkdirs() }
		val safe = name.filter { char -> char.isLetterOrDigit() || char == '.' || char == '_' || char == '-' }
		File(folder, safe.ifEmpty { "file" }).apply { writeBytes(bytes) }
	}
	val uri = FileProvider.getUriForFile(this, "$packageName.files", saved)
	val view = Intent(Intent.ACTION_VIEW).apply {
		setDataAndType(uri, type.mediaType().ifEmpty { "application/octet-stream" })
		addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
	}

	try {
		startActivity(view)
	} catch (_: ActivityNotFoundException) {
		startActivity(Intent.createChooser(view, saved.name))
	} catch (_: Exception) {
		Unit
	}
}
