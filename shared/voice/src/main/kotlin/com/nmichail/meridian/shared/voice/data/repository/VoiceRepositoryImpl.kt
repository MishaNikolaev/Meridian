package com.nmichail.meridian.shared.voice.data.repository

import com.nmichail.meridian.shared.voice.data.api.VoiceApi
import com.nmichail.meridian.shared.voice.data.datasource.VoiceLoudnessDataSource
import com.nmichail.meridian.shared.voice.domain.repository.VoiceRepository
import com.nmichail.meridian.shared.voice.presentation.loudness
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

class VoiceRepositoryImpl @Inject constructor(
	private val api: VoiceApi,
	private val voiceLoudnessDataSource: VoiceLoudnessDataSource,
) : VoiceRepository {
	private val cache = mutableMapOf<String, String>()

	override suspend fun readVoiceTranscript(fileId: String): String {
		val cached = cache[fileId]

		if (cached != null) {
			return cached
		}

		val text = api.transcriptVoice(fileId).text

		cache[fileId] = text

		return text
	}

	override suspend fun readLoudness(fileId: String, load: suspend () -> ByteArray): List<Float> {
		val saved = voiceLoudnessDataSource.read(fileId)

		if (saved != null) {
			return saved
		}

		val bars = try {
			load().loudness().toList()
		} catch (error: CancellationException) {
			throw error
		} catch (_: Exception) {
			emptyList()
		}

		voiceLoudnessDataSource.save(fileId, bars)

		return bars
	}
}
