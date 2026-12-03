package com.nmichail.meridian.features.calls.catalog.domain.usecase

import com.nmichail.meridian.features.calls.catalog.domain.repository.CallsRepository
import com.nmichail.meridian.features.calls.conference.domain.entity.FinishedConference
import javax.inject.Inject

class ReadFinishedConferencesUseCase @Inject constructor(
	private val repository: CallsRepository,
) {
	operator fun invoke(userId: String): List<FinishedConference> = repository.readFinished(userId)
}