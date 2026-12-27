package com.nmichail.meridian.features.bots.presentation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

suspend fun Context.openRecording(name: String, type: String, bytes: ByteArray) {
	val saved = withContext(Dispatchers.IO) {
		val folder = File(cacheDir, "files").apply { mkdirs() }
		val safe = name.filter { char -> char.isLetterOrDigit() || char == '.' || char == '_' || char == '-' }
		File(folder, safe.ifEmpty { "recording" }).apply { writeBytes(bytes) }
	}
	val uri = FileProvider.getUriForFile(this, "$packageName.files", saved)
	val view = Intent(Intent.ACTION_VIEW).apply {
		setDataAndType(uri, type)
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
