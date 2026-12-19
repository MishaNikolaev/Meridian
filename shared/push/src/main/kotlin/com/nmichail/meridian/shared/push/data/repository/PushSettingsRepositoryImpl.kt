package com.nmichail.meridian.shared.push.data.repository

import com.nmichail.meridian.shared.push.data.api.PushSettingsApi
import com.nmichail.meridian.shared.push.data.mapper.toSettingEntity
import com.nmichail.meridian.shared.push.data.mapper.toSettingModel
import com.nmichail.meridian.shared.push.data.model.PushSettingsRequest
import com.nmichail.meridian.shared.push.domain.entity.PushSettings
import com.nmichail.meridian.shared.push.domain.repository.PushSettingsRepository
import javax.inject.Inject

class PushSettingsRepositoryImpl @Inject constructor(
	private val pushSettingsApi: PushSettingsApi,
) : PushSettingsRepository {

	override suspend fun getSettings(): List<PushSettings> {
		val response = pushSettingsApi.getSettings()
		return response.notificationSettings.toSettingEntity()
	}

	override suspend fun updateSettings(notificationSetting: List<PushSettings>): List<PushSettings> {
		val request = PushSettingsRequest(notificationSettings = notificationSetting.toSettingModel())
		val response = pushSettingsApi.putSettings(request)
		return response.notificationSettings.toSettingEntity()
	}
}