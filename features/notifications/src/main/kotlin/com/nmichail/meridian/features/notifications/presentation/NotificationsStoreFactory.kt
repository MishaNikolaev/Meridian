package com.nmichail.meridian.features.notifications.presentation

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.logging.store.LoggingStoreFactory
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.core.presentation.BaseExecutor
import com.nmichail.meridian.features.notifications.presentation.NotificationsStore.Intent
import com.nmichail.meridian.features.notifications.presentation.NotificationsStore.Label
import com.nmichail.meridian.features.notifications.presentation.NotificationsStore.State
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.calls.domain.usecase.LoadCallUseCase
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.entity.NotificationKind
import com.nmichail.meridian.shared.push.domain.usecase.MarkAllNotificationsReadUseCase
import com.nmichail.meridian.shared.push.domain.usecase.MarkNotificationReadUseCase
import com.nmichail.meridian.shared.push.domain.usecase.ObserveNotificationFeedUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest

class NotificationsStoreFactory @Inject constructor(
	private val storeFactory: StoreFactory,
	private val observeNotificationFeedUseCase: ObserveNotificationFeedUseCase,
	private val markNotificationReadUseCase: MarkNotificationReadUseCase,
	private val markAllNotificationsReadUseCase: MarkAllNotificationsReadUseCase,
	private val loadCallUseCase: LoadCallUseCase,
) {

	internal fun create(): NotificationsStore =
		object : NotificationsStore, Store<Intent, State, Label> by LoggingStoreFactory(storeFactory).create(
			name = "NotificationsStore",
			initialState = State.Initial,
			executorFactory = {
				ExecutorImpl(
					observeNotificationFeedUseCase = observeNotificationFeedUseCase,
					markNotificationReadUseCase = markNotificationReadUseCase,
					markAllNotificationsReadUseCase = markAllNotificationsReadUseCase,
					loadCallUseCase = loadCallUseCase,
				)
			},
			reducer = ReducerImpl,
		) {}

	private sealed interface Action

	private sealed interface Msg {
		data object LoadStarted : Msg

		data class Loaded(
			val events: List<NotificationEvent>,
		) : Msg

		data class LoadFailed(
			val message: Int,
		) : Msg
	}

	private class ExecutorImpl(
		private val observeNotificationFeedUseCase: ObserveNotificationFeedUseCase,
		private val markNotificationReadUseCase: MarkNotificationReadUseCase,
		private val markAllNotificationsReadUseCase: MarkAllNotificationsReadUseCase,
		private val loadCallUseCase: LoadCallUseCase,
	) : BaseExecutor<Intent, Action, State, Msg, Label>() {

		override fun executeIntent(intent: Intent) {
			when (intent) {
				is Intent.Load         -> handleLoad()
				is Intent.NavigateBack -> handleNavigateBack()
				is Intent.Open         -> handleOpen(intent.event)
			}
		}

		private fun handleLoad() {
			if (state() is State.Loading || state() is State.Content) {
				return
			}

			dispatch(Msg.LoadStarted)

			launchSafe {
				markAllNotificationsReadUseCase()
				observeNotificationFeedUseCase().collectLatest { events ->
					dispatch(Msg.Loaded(events = events))
				}
			} catch { _ ->
				dispatch(
					Msg.LoadFailed(
						message = UiR.string.error_title,
					),
				)
			}
		}

		private fun handleOpen(event: NotificationEvent) {
			launchSafe {
				markNotificationReadUseCase(event.id)
			} catch { _ -> }

			when (event.kind) {
				NotificationKind.MESSAGE -> handleNavigateToMessage(event)
				NotificationKind.CALL    -> handleOpenCall(event)
				NotificationKind.MISSED  -> handleOpenConversation(event)
			}
		}

		private fun handleOpenCall(event: NotificationEvent) {
			launchSafe {
				val ringing = event.callId.isNotBlank() &&
					loadCallUseCase(event.callId).state == CallPhase.RINGING
				if (ringing) {
					handleNavigateToIncomingCall(event)
				} else {
					handleOpenConversation(event)
				}
			} catch { _ ->
				handleOpenConversation(event)
			}
		}

		private fun handleNavigateToMessage(event: NotificationEvent) {
			publish(
				Label.NavigateToConversation(
					chatId = event.chatId,
					title = event.chatTitle.ifBlank { event.title },
					corporate = event.corporate,
					personId = event.personId,
					rootMessageId = event.threadRoot.ifBlank { null },
					focusedMessageId = event.messageId.ifBlank { null },
				),
			)
		}

		private fun handleOpenConversation(event: NotificationEvent) {
			publish(
				Label.NavigateToConversation(
					chatId = event.chatId,
					title = event.chatTitle.ifBlank { event.title },
					corporate = event.corporate,
					personId = event.personId,
					rootMessageId = null,
					focusedMessageId = null,
				),
			)
		}

		private fun handleNavigateToIncomingCall(event: NotificationEvent) {
			publish(
				Label.NavigateToIncomingCall(
					chatId = event.chatId,
					title = event.chatTitle.ifBlank { event.title },
					personId = event.personId,
					callId = event.callId,
					video = event.video,
				),
			)
		}

		private fun handleNavigateBack() {
			publish(Label.NavigateBack)
		}
	}

	private object ReducerImpl : Reducer<State, Msg> {

		override fun State.reduce(msg: Msg): State =
			when (msg) {
				is Msg.LoadStarted -> State.Loading

				is Msg.Loaded      -> State.Content(
					events = msg.events,
				)

				is Msg.LoadFailed  -> State.Error(
					message = msg.message,
				)
			}
	}
}