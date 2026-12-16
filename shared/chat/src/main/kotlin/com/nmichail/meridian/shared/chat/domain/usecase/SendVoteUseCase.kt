package com.nmichail.meridian.shared.chat.domain.usecase

import com.nmichail.meridian.shared.chat.domain.entity.Vote
import com.nmichail.meridian.shared.chat.domain.repository.ChatRepository
import javax.inject.Inject

class SendVoteUseCase @Inject constructor(
	private val repository: ChatRepository,
) : suspend (String, Vote) -> Unit by repository::sendVote