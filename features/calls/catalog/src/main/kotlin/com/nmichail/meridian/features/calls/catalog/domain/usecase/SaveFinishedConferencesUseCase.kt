package com.nmichail.meridian.features.calls.catalog.domain.usecase

import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference
import com.nmichail.meridian.shared.calls.domain.repository.ConferencesRepository
import javax.inject.Inject

class SaveFinishedConferencesUseCase @Inject constructor(
	private val repository: ConferencesRepository,
) {
	operator fun invoke(userId: String, items: List<FinishedConference>) {
		repository.saveFinished(userId, items)
	}
}