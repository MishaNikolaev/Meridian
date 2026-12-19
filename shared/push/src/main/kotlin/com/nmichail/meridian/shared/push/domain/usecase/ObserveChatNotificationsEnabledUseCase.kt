package com.nmichail.meridian.shared.push.domain.usecase

import com.nmichail.meridian.shared.push.domain.repository.ChatNotificationSettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveChatNotificationsEnabledUseCase @Inject constructor(
	private val repository: ChatNotificationSettingsRepository,
) {

	operator fun invoke(chatId: String): Flow<Boolean> = repository.observeEnabled(chatId)
}