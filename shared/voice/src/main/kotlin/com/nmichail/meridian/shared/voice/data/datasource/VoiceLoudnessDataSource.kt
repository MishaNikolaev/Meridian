package com.nmichail.meridian.shared.voice.data.datasource

import android.content.Context
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface VoiceLoudnessDataSource {
	suspend fun read(fileId: String): List<Float>?

	suspend fun save(fileId: String, bars: List<Float>)
}

class VoiceLoudnessDataSourceImpl(
	private val context: Context,
) : VoiceLoudnessDataSource {
	override suspend fun read(fileId: String): List<Float>? = withContext(Dispatchers.IO) {
		val file = file(fileId)

		if (!file.exists()) {
			return@withContext null
		}

		val bars = file.readText().split(' ').mapNotNull { value -> value.toFloatOrNull() }

		bars.takeIf { ready -> ready.isNotEmpty() }
	}

	override suspend fun save(fileId: String, bars: List<Float>) {
		if (fileId.isEmpty() || bars.isEmpty()) {
			return
		}

		withContext(Dispatchers.IO) {
			file(fileId).writeText(bars.joinToString(separator = " "))
		}
	}

	private fun file(fileId: String): File {
		val folder = File(context.cacheDir, "voice-loudness")

		folder.mkdirs()

		val name = fileId.map { symbol ->
			if (symbol.isLetterOrDigit()) symbol else '_'
		}.joinToString(separator = "")

		return File(folder, name)
	}
}
