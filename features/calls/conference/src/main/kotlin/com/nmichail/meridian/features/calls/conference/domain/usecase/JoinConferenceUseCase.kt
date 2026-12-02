package com.nmichail.meridian.features.calls.conference.domain.usecase

import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceAccess
import com.nmichail.meridian.features.calls.conference.domain.repository.ConferenceRepository
import javax.inject.Inject

class JoinConferenceUseCase @Inject constructor(
	private val repository: ConferenceRepository,
) {
	suspend operator fun invoke(code: String): ConferenceAccess = repository.joinConference(code)
}