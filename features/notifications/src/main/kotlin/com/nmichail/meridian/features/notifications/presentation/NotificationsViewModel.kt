package com.nmichail.meridian.features.notifications.presentation

import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.calls.domain.usecase.LoadCallUseCase
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.entity.NotificationKind
import com.nmichail.meridian.shared.push.domain.usecase.MarkAllNotificationsReadUseCase
import com.nmichail.meridian.shared.push.domain.usecase.MarkNotificationReadUseCase
import com.nmichail.meridian.shared.push.domain.usecase.ObserveNotificationFeedUseCase
import com.nmichail.meridian.component.ui.R as UiR
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest

class NotificationsViewModel @Inject constructor(
	private val observeNotificationFeedUseCase: ObserveNotificationFeedUseCase,
	private val markNotificationReadUseCase: MarkNotificationReadUseCase,
	private val markAllNotificationsReadUseCase: MarkAllNotificationsReadUseCase,
	private val loadCallUseCase: LoadCallUseCase,
	private val router: NotificationsRouter,
) : BaseViewModel<NotificationsState, NotificationsIntent, Nothing>() {

	private var feedJob: Job? = null

	override fun initState(): NotificationsState = NotificationsState.Initial

	override fun applyIntent(intent: NotificationsIntent) {
		when (intent) {
			is NotificationsIntent.Load         -> handleLoad()
			is NotificationsIntent.NavigateBack -> handleNavigateBack()
			is NotificationsIntent.Open         -> handleOpen(intent.event)
		}
	}

	private fun handleLoad() {
		if (feedJob?.isActive == true) {
			return
		}
		setState(NotificationsState.Loading)
		feedJob = launchTry {
			markAllNotificationsReadUseCase()
			observeNotificationFeedUseCase().collectLatest { events ->
				setState(
					NotificationsState.Content(
						items = events.map { event ->
							NotificationItem(event = event, timeLabel = formatTime(event.createdAt))
						},
					),
				)
			}
		} catch { _ ->
			feedJob = null
			setState(NotificationsState.Error(message = UiR.string.error_title))
		}
	}

	private fun handleNavigateBack() {
		router.navigateBack()
	}

	private fun handleOpen(event: NotificationEvent) {
		launchTry {
			markNotificationReadUseCase(event.id)
		} catch { _ ->
			// ignored
		}
		when (event.kind) {
			NotificationKind.MESSAGE -> router.openConversation(
				chatId = event.chatId,
				title = event.chatTitle.ifBlank { event.title },
				corporate = event.corporate,
				personId = event.personId,
				rootMessageId = event.threadRoot.ifBlank { null },
				focusedMessageId = event.messageId.ifBlank { null },
			)

			NotificationKind.CALL -> handleOpenCall(event)

			NotificationKind.MISSED -> handleOpenConversation(event)
		}
	}

	private fun handleOpenCall(event: NotificationEvent) {
		launchTry {
			val ringing = event.callId.isNotBlank() &&
				loadCallUseCase(event.callId).state == CallPhase.RINGING
			if (ringing) {
				router.openIncomingCall(
					chatId = event.chatId,
					title = event.chatTitle.ifBlank { event.title },
					personId = event.personId,
					callId = event.callId,
					video = event.video,
				)
			} else {
				handleOpenConversation(event)
			}
		} catch { _ ->
			handleOpenConversation(event)
		}
	}

	private fun handleOpenConversation(event: NotificationEvent) {
		router.openConversation(
			chatId = event.chatId,
			title = event.chatTitle.ifBlank { event.title },
			corporate = event.corporate,
			personId = event.personId,
			rootMessageId = null,
			focusedMessageId = null,
		)
	}

	private fun formatTime(millis: Long): String {
		val date = Date(millis)
		val today = Calendar.getInstance()
		val value = Calendar.getInstance().apply { time = date }
		val sameDay = today.get(Calendar.YEAR) == value.get(Calendar.YEAR) &&
			today.get(Calendar.DAY_OF_YEAR) == value.get(Calendar.DAY_OF_YEAR)
		val pattern = if (sameDay) "HH:mm" else "dd.MM HH:mm"
		return SimpleDateFormat(pattern, Locale.getDefault()).format(date)
	}
}