package com.nmichail.meridian.features.chat.domain.usecase

import com.nmichail.meridian.features.chat.domain.repository.ChatRepository
import javax.inject.Inject

class GetChatTextUseCase @Inject constructor(
	private val chatRepository: ChatRepository,
) : () -> String by chatRepository::getText