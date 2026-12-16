package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.PollEnd
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import javax.inject.Inject

class SendPollEndUseCase @Inject constructor(
	private val repository: ChatRepository,
) : suspend (String, PollEnd) -> Unit by repository::sendPollEnd