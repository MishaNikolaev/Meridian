package com.nmichail.meridian.shared.voice.domain.usecase

import com.nmichail.meridian.shared.voice.domain.repository.VoiceRepository
import javax.inject.Inject

class ReadVoiceTranscriptUseCase @Inject constructor(
	private val repository: VoiceRepository,
) : suspend (String) -> String by repository::readVoiceTranscript
