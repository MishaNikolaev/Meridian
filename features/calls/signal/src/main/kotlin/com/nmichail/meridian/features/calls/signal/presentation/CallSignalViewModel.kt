package com.nmichail.meridian.features.calls.signal.presentation

import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.calls.signal.domain.entity.SignalCall
import com.nmichail.meridian.features.calls.signal.domain.usecase.LoadSignalsUseCase
import com.nmichail.meridian.features.calls.signal.domain.usecase.SendSignalUseCase
import com.nmichail.meridian.shared.calls.domain.usecase.StartCallUseCase
import com.nmichail.meridian.shared.calls.domain.usecase.UpdateCallUseCase
import javax.inject.Inject
import kotlinx.coroutines.Job

class CallSignalViewModel @Inject constructor(
	private val startCallUseCase: StartCallUseCase,
	private val updateCallUseCase: UpdateCallUseCase,
	private val sendSignalUseCase: SendSignalUseCase,
	private val loadSignalsUseCase: LoadSignalsUseCase,
	private val errorDelegate: ErrorDelegate,
) : BaseViewModel<CallSignalState, CallSignalIntent, Nothing>() {

	private var signalJob: Job? = null
	private var activeCall: SignalCall? = null

	override fun initState(): CallSignalState = CallSignalState.Initial

	override fun applyIntent(intent: CallSignalIntent) {
		when (intent) {
			is CallSignalIntent.Place -> handlePlace(intent)
			is CallSignalIntent.Update -> handleUpdate(intent)
			is CallSignalIntent.Start -> handleStart(intent)
			is CallSignalIntent.Stop -> handleStop()
			is CallSignalIntent.Outgoing -> handleOutgoing(intent)
		}
	}

	private fun handlePlace(intent: CallSignalIntent.Place) {
		if (state.value !is CallSignalState.Initial && state.value !is CallSignalState.Error) {
			return
		}
		setState(CallSignalState.Loading)

		launchTry {
			handleStartCall(intent)
		} catch ::handlePlaceFailure
	}

	private suspend fun handleStartCall(intent: CallSignalIntent.Place) {
		val call = startCallUseCase(intent.chatId, intent.media)
		setState(
			CallSignalState.Content(
				callId = call.callId,
				chatId = intent.chatId,
				phase = call.state,
				signals = emptyList(),
			),
		)
	}

	private fun handlePlaceFailure(error: Exception) {
		setState(CallSignalState.Error(message = error.userMessage()))
		errorDelegate.processNonBlockingError(error)
	}

	private fun handleUpdate(intent: CallSignalIntent.Update) {
		if (intent.callId.isEmpty()) {
			return
		}
		launchTry {
			handleUpdateCall(intent)
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
	}

	private suspend fun handleUpdateCall(intent: CallSignalIntent.Update) {
		val call = updateCallUseCase(intent.callId, intent.phase)
		setState(
			CallSignalState.Content(
				callId = intent.callId,
				chatId = call.chatId,
				phase = intent.phase,
				signals = emptyList(),
			),
		)
	}

	private fun handleStart(intent: CallSignalIntent.Start) {
		if (intent.callId.isEmpty() || intent.chatId.isEmpty()) {
			return
		}

		val call = SignalCall(intent.callId, intent.chatId)
		if (activeCall == call && signalJob?.isActive == true) {
			return
		}

		signalJob?.cancel()
		activeCall = call

		signalJob = launchTry {
			handleRead(call)
		} catch ::handleReadFailure
	}

	private fun handleReadFailure(error: Exception) {
		errorDelegate.processNonBlockingError(error)
	}

	private fun handleStop() {
		signalJob?.cancel()
		signalJob = null
		activeCall = null

		if (state.value is CallSignalState.Content) {
			setState(CallSignalState.Initial)
		}
	}

	private fun handleOutgoing(intent: CallSignalIntent.Outgoing) {
		if (intent.callId.isEmpty() || intent.chatId.isEmpty()) {
			return
		}
		launchTry {
			sendSignalUseCase(SignalCall(intent.callId, intent.chatId), intent.body)
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
	}

	private suspend fun handleRead(call: SignalCall) {
		if (signalJob?.isActive == false) {
			return
		}

		val current = state.value as? CallSignalState.Content
		setState(
			CallSignalState.Content(
				callId = call.callId,
				chatId = call.chatId,
				phase = current?.takeIf { it.callId == call.callId }?.phase,
				signals = loadSignalsUseCase(call),
			),
		)
	}
}