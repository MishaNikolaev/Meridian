package com.nmichail.meridian.shared.push.domain.usecase

import com.nmichail.meridian.shared.push.domain.repository.ChatNotificationSettingsRepository
import javax.inject.Inject

class IsChatNotificationsEnabledUseCase @Inject constructor(
	private val repository: ChatNotificationSettingsRepository,
) {

	operator fun invoke(chatId: String): Boolean = repository.readEnabled(chatId)
}