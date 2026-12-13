package com.nmichail.meridian.shared.voice.domain.usecase

import com.nmichail.meridian.shared.voice.domain.repository.VoiceRepository
import javax.inject.Inject

class ReadVoiceLoudnessUseCase @Inject constructor(
	private val repository: VoiceRepository,
) {
	suspend operator fun invoke(fileId: String, load: suspend () -> ByteArray): List<Float> =
		repository.readLoudness(fileId, load)
}