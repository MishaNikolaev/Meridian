package com.nmichail.meridian.features.calls.conference.domain.usecase

import com.nmichail.meridian.features.calls.conference.domain.repository.ConferenceRepository
import javax.inject.Inject

class ReadPlannedRecordUseCase @Inject constructor(
	private val repository: ConferenceRepository,
) {
	suspend operator fun invoke(code: String): Boolean = repository.plannedRecord(code)
}
