package com.nmichail.meridian.shared.push.domain.usecase

import com.nmichail.meridian.shared.push.domain.entity.PushSettings
import com.nmichail.meridian.shared.push.domain.repository.PushSettingsRepository
import javax.inject.Inject

class UpdatePushSettingsUseCase @Inject constructor(
	private val pushSettingsRepository: PushSettingsRepository,
) {

	suspend operator fun invoke(settings: List<PushSettings>): List<PushSettings> =
		pushSettingsRepository.updateSettings(settings)
}