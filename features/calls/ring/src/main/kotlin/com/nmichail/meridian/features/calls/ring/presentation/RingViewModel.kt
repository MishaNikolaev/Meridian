package com.nmichail.meridian.features.calls.ring.presentation

import com.nmichail.meridian.core.network.error.GatewayCode
import com.nmichail.meridian.core.network.error.GatewayException
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.presentation.NonBlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.calls.ring.RingRouter
import com.nmichail.meridian.shared.calls.domain.entity.CallMedia
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.calls.domain.usecase.UpdateCallUseCase
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatUseCase
import com.nmichail.meridian.shared.session.domain.usecase.GetUserIdUseCase
import javax.inject.Inject

class RingViewModel @Inject constructor(
	private val router: RingRouter,
	private val readChatUseCase: ReadChatUseCase,
	private val updateCallUseCase: UpdateCallUseCase,
	private val getUserIdUseCase: GetUserIdUseCase,
	private val errorDelegate: ErrorDelegate,
) : BaseViewModel<RingState, RingIntent, RingEvent>() {

	override fun initState(): RingState = RingState.Initial

	override fun applyIntent(intent: RingIntent) {
		when (intent) {
			is RingIntent.Update  -> handleUpdate(intent)
			is RingIntent.Answer  -> handleAnswer(intent)
			is RingIntent.Decline -> handleDecline(intent.callId)
			is RingIntent.Open    -> handleOpen(intent)
		}
	}

	private fun handleUpdate(intent: RingIntent.Update) {
		when (intent.phase) {
			CallPhase.RINGING                                                         -> handleShow(
				callId = intent.callId,
				chatId = intent.chatId,
				actorUserId = intent.actorUserId,
				media = intent.media,
			)

			CallPhase.DECLINED, CallPhase.ENDED, CallPhase.MISSED, CallPhase.ACCEPTED -> handleHide(intent.callId)
		}
	}

	private fun handleShow(
		callId: String,
		chatId: String,
		actorUserId: String,
		media: CallMedia,
	) {
		val currentUserId = getUserIdUseCase().orEmpty()
		if (actorUserId.isEmpty() || actorUserId == currentUserId) {
			return
		}

		when (val current = state.value) {
			RingState.Initial, is RingState.Loading -> if (current is RingState.Loading && current.callId == callId) {
				return
			}

			is RingState.Content                    -> if (current.callId == callId) {
				return
			}
			is RingState.Error                      -> Unit
		}

		val video = media == CallMedia.VIDEO

		setState(
			RingState.Loading(
				callId = callId,
				chatId = chatId,
				video = video,
			),
		)

		launchTry {
			val chat = readChatUseCase(chatId)
			val personId = if (chat.type == ChatType.DIRECT) {
				chat.personId.orEmpty().ifEmpty { actorUserId }
			} else {
				""
			}
			val title = chat.title

			setState(
				RingState.Content(
					callId = callId,
					chatId = chatId,
					title = title,
					personId = personId,
					video = video,
				),
			)
		} catch ::handleFailure
	}

	private fun handleHide(callId: String) {
		val currentId = when (val current = state.value) {
			is RingState.Loading                  -> current.callId
			is RingState.Content                  -> current.callId
			RingState.Initial, is RingState.Error -> null
		}

		if (currentId == callId) {
			setState(RingState.Initial)
		}
	}

	private fun handleAnswer(intent: RingIntent.Answer) {
		launchTry {
			updateCallUseCase(intent.callId, CallPhase.ACCEPTED)
			handleHide(intent.callId)
			setEvent(RingEvent.Accepted(intent.callId))
		} catch { error ->
			if (error.finishedCall()) {
				handleHide(intent.callId)
				setEvent(RingEvent.Closed(intent.callId))
			} else {
				handleFailure(error)
			}
		}
	}

	private fun handleDecline(callId: String) {
		launchTry {
			updateCallUseCase(callId, CallPhase.DECLINED)
			handleHide(callId)
			setEvent(RingEvent.Closed(callId))
		} catch { error ->
			if (error.finishedCall()) {
				handleHide(callId)
				setEvent(RingEvent.Closed(callId))
			} else {
				handleFailure(error)
			}
		}
	}

	private fun handleOpen(intent: RingIntent.Open) {
		router.openIncoming(
			chatId = intent.chatId,
			title = intent.title,
			personId = intent.personId,
			callId = intent.callId,
			video = intent.video,
			accepted = intent.accepted,
		)
	}

	private fun handleFailure(error: Exception) {
		if (errorDelegate.processNonBlockingError(error) is NonBlockingErrorProcessResult.Handled) {
			return
		}
		setState(RingState.Error(message = error.userMessage()))
	}
}

private fun Exception.finishedCall(): Boolean =
	this is GatewayException && code == GatewayCode.CALL_FINISHED