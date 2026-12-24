package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.PersonStatus
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import javax.inject.Inject

class LoadStatusUseCase @Inject constructor(
	private val repository: ChatRepository,
) : suspend (String) -> PersonStatus by repository::loadStatus