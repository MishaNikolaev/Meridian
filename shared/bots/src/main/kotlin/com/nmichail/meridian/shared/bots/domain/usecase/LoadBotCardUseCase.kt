package com.nmichail.meridian.shared.bots.domain.usecase

import com.nmichail.meridian.shared.bots.domain.entity.BotCard
import com.nmichail.meridian.shared.bots.domain.repository.BotRepository
import javax.inject.Inject

class LoadBotCardUseCase @Inject constructor(
	private val repository: BotRepository,
) : suspend () -> BotCard by repository::getBotCard