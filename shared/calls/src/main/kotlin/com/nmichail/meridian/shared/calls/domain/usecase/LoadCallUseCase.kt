package com.nmichail.meridian.shared.calls.domain.usecase

import com.nmichail.meridian.shared.calls.domain.entity.PlacedCall
import com.nmichail.meridian.shared.calls.domain.repository.PhoneRepository
import javax.inject.Inject

class LoadCallUseCase @Inject constructor(
	private val repository: PhoneRepository,
) : suspend (String) -> PlacedCall by repository::loadCall