package com.nmichail.meridian.shared.voice.domain.repository

interface VoiceRepository {
	suspend fun readVoiceTranscript(fileId: String): String

	suspend fun readLoudness(fileId: String, load: suspend () -> ByteArray): List<Float>
}