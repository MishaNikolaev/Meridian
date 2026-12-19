package com.nmichail.meridian.shared.push.di

import com.nmichail.meridian.shared.push.domain.scenario.RegisterPushTokenScenario
import com.nmichail.meridian.shared.push.domain.usecase.AppendNotificationUseCase
import com.nmichail.meridian.shared.push.domain.usecase.GetPushSettingsUseCase
import com.nmichail.meridian.shared.push.domain.usecase.IsChatNotificationsEnabledUseCase
import com.nmichail.meridian.shared.push.domain.usecase.MarkAllNotificationsReadUseCase
import com.nmichail.meridian.shared.push.domain.usecase.MarkNotificationReadUseCase
import com.nmichail.meridian.shared.push.domain.usecase.ObserveChatNotificationsEnabledUseCase
import com.nmichail.meridian.shared.push.domain.usecase.ObserveNotificationFeedUseCase
import com.nmichail.meridian.shared.push.domain.usecase.SendPushTokenUseCase
import com.nmichail.meridian.shared.push.domain.usecase.SetChatNotificationsEnabledUseCase
import com.nmichail.meridian.shared.push.domain.usecase.UnreadNotificationCountUseCase
import com.nmichail.meridian.shared.push.domain.usecase.UpdatePushSettingsUseCase
import com.nmichail.meridian.shared.push.worker.PushWorkerFactory

@Suppress("TooManyFunctions")
interface PushApi {

	fun getPushSettingsUseCase(): GetPushSettingsUseCase

	fun updatePushSettingsUseCase(): UpdatePushSettingsUseCase

	fun registerPushTokenScenario(): RegisterPushTokenScenario

	fun sendPushTokenUseCase(): SendPushTokenUseCase

	fun pushWorkerFactory(): PushWorkerFactory

	fun appendNotificationUseCase(): AppendNotificationUseCase

	fun observeNotificationFeedUseCase(): ObserveNotificationFeedUseCase

	fun markNotificationReadUseCase(): MarkNotificationReadUseCase

	fun markAllNotificationsReadUseCase(): MarkAllNotificationsReadUseCase

	fun unreadNotificationCountUseCase(): UnreadNotificationCountUseCase

	fun isChatNotificationsEnabledUseCase(): IsChatNotificationsEnabledUseCase

	fun observeChatNotificationsEnabledUseCase(): ObserveChatNotificationsEnabledUseCase

	fun setChatNotificationsEnabledUseCase(): SetChatNotificationsEnabledUseCase
}