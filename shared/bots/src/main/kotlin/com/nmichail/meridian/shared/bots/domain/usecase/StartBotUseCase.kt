package com.nmichail.meridian.shared.bots.domain.usecase

import com.nmichail.meridian.shared.bots.domain.entity.BotCard
import com.nmichail.meridian.shared.bots.domain.repository.BotRepository
import javax.inject.Inject

class StartBotUseCase @Inject constructor(
	private val repository: BotRepository,
) : suspend () -> BotCard by repository::startBot