package com.nmichail.meridian.shared.push.domain.repository

import kotlinx.coroutines.flow.Flow

interface ChatNotificationSettingsRepository {

	fun readEnabled(chatId: String): Boolean

	fun observeEnabled(chatId: String): Flow<Boolean>

	suspend fun saveEnabled(chatId: String, enabled: Boolean)
}