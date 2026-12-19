package com.nmichail.meridian.shared.push.domain.usecase

import com.nmichail.meridian.shared.push.domain.repository.ChatNotificationSettingsRepository
import javax.inject.Inject

class SetChatNotificationsEnabledUseCase @Inject constructor(
	private val repository: ChatNotificationSettingsRepository,
) {

	suspend operator fun invoke(chatId: String, enabled: Boolean) {
		repository.saveEnabled(chatId, enabled)
	}
}