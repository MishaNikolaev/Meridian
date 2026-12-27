package com.nmichail.meridian.shared.calls.domain.usecase

import com.nmichail.meridian.shared.calls.domain.entity.CallRelay
import com.nmichail.meridian.shared.calls.domain.repository.CallIceRepository
import javax.inject.Inject

class LoadCallIceUseCase @Inject constructor(
	private val repository: CallIceRepository,
) : suspend () -> CallRelay by repository::loadCallIce