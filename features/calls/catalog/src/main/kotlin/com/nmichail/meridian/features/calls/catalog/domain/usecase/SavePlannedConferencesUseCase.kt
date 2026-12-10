package com.nmichail.meridian.features.calls.catalog.domain.usecase

import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference
import com.nmichail.meridian.shared.calls.domain.repository.ConferencesRepository
import javax.inject.Inject

class SavePlannedConferencesUseCase @Inject constructor(
	private val repository: ConferencesRepository,
) {

	suspend operator fun invoke(userId: String, items: List<PlannedConference>) {
		repository.savePlanned(userId, items)
	}
}