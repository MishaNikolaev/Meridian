package com.nmichail.meridian.shared.signal.domain.usecase

import com.nmichail.meridian.shared.signal.domain.entity.SignalCall
import com.nmichail.meridian.shared.signal.domain.repository.SignalRepository
import javax.inject.Inject

class SendSignalUseCase @Inject constructor(
	private val repository: SignalRepository,
) : suspend (SignalCall, String) -> Unit by repository::sendSignal