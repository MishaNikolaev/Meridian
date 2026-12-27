package com.nmichail.meridian.features.push.presentation.ui

import android.content.Context
import com.nmichail.meridian.core.di.ApplicationContext
import com.nmichail.meridian.core.network.session.SessionRepository
import com.nmichail.meridian.features.push.domain.PushMessageSink
import com.nmichail.meridian.features.push.domain.entity.PushDataEntity
import com.nmichail.meridian.features.push.domain.entity.PushType
import com.nmichail.meridian.features.push.domain.scenario.RecordPushNotificationScenario
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.entity.NotificationKind
import com.nmichail.meridian.shared.push.domain.scenario.RegisterPushTokenScenario
import com.nmichail.meridian.shared.push.domain.usecase.IsChatNotificationsEnabledUseCase
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class PushController @Inject constructor(
	@ApplicationContext private val context: Context,
	private val registerPushTokenScenario: RegisterPushTokenScenario,
	private val recordPushNotificationScenario: RecordPushNotificationScenario,
	private val isChatNotificationsEnabledUseCase: IsChatNotificationsEnabledUseCase,
	private val pushView: PushView,
	private val sessionRepository: SessionRepository,
) : PushMessageSink {

	private companion object {
		const val RINGING = "RINGING"
		const val MISSED = "MISSED"
		const val VOICE_LABEL = "Голосовое сообщение"
		const val BOT_CHAT = "bot:review"
	}

	private val dispatcher: CoroutineDispatcher = Dispatchers.Main
	private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)

	override fun handleNewToken() {
		if (sessionRepository.getAccessToken().isNullOrBlank()) {
			return
		}
		scope.launch { registerPushTokenScenario() }
	}

	override fun handleMessageReceived(data: PushDataEntity) {
		when (data.pushType) {
			PushType.CHAT, PushType.GROUP -> {
				if (!isChatNotificationsEnabledUseCase(data.chatId)) {
					return
				}
				val normalized = data.copy(body = withVoiceLabel(data.body))
				scope.launch { recordPushNotificationScenario(normalized.toMessageEvent()) }
				if (normalized.pushType == PushType.CHAT) {
					pushView.showChatPush(normalized)
				} else {
					pushView.showGroupPush(normalized)
				}
			}

			PushType.CALL -> {
				val ringing = data.state.isBlank() || data.state == RINGING
				val missed = data.state == MISSED
				when {
					ringing -> {
						scope.launch { recordPushNotificationScenario(data.toCallEvent(NotificationKind.CALL)) }
						pushView.showCallPush(data)
					}

					missed -> {
						scope.launch { recordPushNotificationScenario(data.toCallEvent(NotificationKind.MISSED)) }
						pushView.showCallPush(data)
					}

					else -> pushView.showCallPush(data)
				}
			}
		}
	}

	fun cancelCall(callId: String) {
		cancelCallPush(context, callId)
	}

	private fun PushDataEntity.toMessageEvent(): NotificationEvent =
		NotificationEvent(
			id = UUID.randomUUID().toString(),
			kind = NotificationKind.MESSAGE,
			title = title,
			body = body,
			chatId = chatId,
			messageId = messageId,
			threadRoot = threadRoot,
			callId = "",
			personId = personId,
			chatTitle = chatTitle.ifBlank { title },
			corporate = corporate && pushType != PushType.GROUP,
			video = false,
			photoId = if (chatId == BOT_CHAT) BOT_CHAT else photoId,
			createdAt = System.currentTimeMillis(),
			read = false,
		)

	private fun PushDataEntity.toCallEvent(kind: NotificationKind): NotificationEvent =
		NotificationEvent(
			id = UUID.randomUUID().toString(),
			kind = kind,
			title = title,
			body = body,
			chatId = chatId,
			messageId = "",
			threadRoot = "",
			callId = callId,
			personId = personId,
			chatTitle = chatTitle.ifBlank { title },
			corporate = corporate,
			video = video,
			photoId = photoId,
			createdAt = System.currentTimeMillis(),
			read = false,
		)

	private fun withVoiceLabel(body: String): String {
		val preview = body.substringAfter(": ").takeIf { value -> value != body } ?: body
		if (!preview.startsWith("voice-") || !preview.endsWith(".m4a")) {
			return body
		}
		val author = body.substringBefore(": ").takeIf { value -> value != body && value.isNotBlank() }
		return if (author == null) VOICE_LABEL else "$author: $VOICE_LABEL"
	}
}
