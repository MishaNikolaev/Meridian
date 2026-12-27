package com.nmichail.meridian.features.calls.conference.domain.usecase

import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceRecording
import com.nmichail.meridian.features.calls.conference.domain.repository.ConferenceRepository
import javax.inject.Inject

class StopConferenceRecordUseCase @Inject constructor(
	private val repository: ConferenceRepository,
) {
	suspend operator fun invoke(code: String): ConferenceRecording = repository.stopRecord(code)
}
