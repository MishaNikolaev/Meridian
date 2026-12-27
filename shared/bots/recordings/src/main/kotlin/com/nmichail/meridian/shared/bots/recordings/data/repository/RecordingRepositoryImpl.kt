package com.nmichail.meridian.shared.bots.recordings.data.repository

import com.nmichail.meridian.shared.bots.recordings.data.api.RecordingApi
import com.nmichail.meridian.shared.bots.recordings.domain.entity.RecordingFile
import com.nmichail.meridian.shared.bots.recordings.domain.repository.RecordingRepository
import javax.inject.Inject

class RecordingRepositoryImpl @Inject constructor(
	private val recordings: RecordingApi,
) : RecordingRepository {
	private companion object {
		const val OGG_MARK = "OggS"
	}

	override suspend fun downloadRecord(id: String, format: String): RecordingFile {
		val bytes = recordings.downloadRecord(id, format)
		return when (format) {
			"audio" -> audioFile(id, bytes)
			else -> RecordingFile(
				name = "$id-video.mp4",
				type = "video/mp4",
				bytes = bytes,
			)
		}
	}

	private fun audioFile(id: String, bytes: ByteArray): RecordingFile {
		val ogg = bytes.take(OGG_MARK.length).toByteArray().contentEquals(OGG_MARK.encodeToByteArray())
		return if (ogg) {
			RecordingFile(
				name = "$id-audio.ogg",
				type = "audio/ogg",
				bytes = bytes,
			)
		} else {
			RecordingFile(
				name = "$id-audio.m4a",
				type = "audio/mp4",
				bytes = bytes,
			)
		}
	}
}
