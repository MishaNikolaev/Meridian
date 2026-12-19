package com.nmichail.meridian.shared.push.domain.repository

import com.nmichail.meridian.shared.push.domain.entity.PushSettings

interface PushSettingsRepository {

	suspend fun getSettings(): List<PushSettings>

	suspend fun updateSettings(notificationSetting: List<PushSettings>): List<PushSettings>
}