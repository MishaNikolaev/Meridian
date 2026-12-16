package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.Poll
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import javax.inject.Inject

class SendPollUseCase @Inject constructor(
	private val repository: ChatRepository,
) : suspend (String, String, Poll) -> Unit by repository::sendPoll