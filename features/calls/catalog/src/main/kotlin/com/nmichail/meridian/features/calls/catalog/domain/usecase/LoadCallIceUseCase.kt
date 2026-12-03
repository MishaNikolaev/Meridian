package com.nmichail.meridian.features.calls.catalog.domain.usecase

import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRelay
import com.nmichail.meridian.features.calls.catalog.domain.repository.CallsRepository
import javax.inject.Inject

class LoadCallIceUseCase @Inject constructor(
	private val repository: CallsRepository,
) : suspend () -> CallRelay by repository::loadCallIce