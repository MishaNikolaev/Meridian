package com.nmichail.meridian.features.calls.personal.presentation

import android.os.SystemClock
import com.nmichail.meridian.core.network.error.GatewayCode
import com.nmichail.meridian.core.network.error.GatewayException
import com.nmichail.meridian.core.network.error.presentation.ErrorDelegate
import com.nmichail.meridian.core.network.error.presentation.NonBlockingErrorProcessResult
import com.nmichail.meridian.core.network.error.userMessage
import com.nmichail.meridian.component.photopicker.domain.usecase.NoteFacesUseCase
import com.nmichail.meridian.component.photopicker.domain.usecase.ReadChatPhotoUseCase
import com.nmichail.meridian.core.presentation.BaseViewModel
import com.nmichail.meridian.features.calls.catalog.domain.usecase.LoadCallIceUseCase
import com.nmichail.meridian.features.calls.catalog.presentation.CallsRouter
import com.nmichail.meridian.features.calls.personal.presentation.compose.call.media.CallConnection
import com.nmichail.meridian.features.calls.personal.presentation.compose.call.media.CallBinding
import com.nmichail.meridian.features.calls.ring.OutgoingRing
import com.nmichail.meridian.features.calls.signal.domain.entity.SignalCall
import com.nmichail.meridian.features.calls.signal.domain.usecase.LoadSignalsUseCase
import com.nmichail.meridian.features.calls.signal.domain.usecase.SendSignalUseCase
import com.nmichail.meridian.shared.calls.domain.entity.CallMedia
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.calls.domain.entity.RingStage
import com.nmichail.meridian.shared.calls.domain.usecase.LoadCallUseCase
import com.nmichail.meridian.shared.calls.domain.usecase.StartCallUseCase
import com.nmichail.meridian.shared.calls.domain.usecase.UpdateCallUseCase
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import com.nmichail.meridian.shared.chat.domain.realtime.ChatRealtime
import com.nmichail.meridian.shared.chat.domain.usecase.ReadChatUseCase
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import org.webrtc.SurfaceViewRenderer

class PersonalCallViewModel @Inject constructor(
	private val realtime: ChatRealtime,
	private val loadSignalsUseCase: LoadSignalsUseCase,
	private val sendSignalUseCase: SendSignalUseCase,
	private val startCallUseCase: StartCallUseCase,
	private val loadCallUseCase: LoadCallUseCase,
	private val updateCallUseCase: UpdateCallUseCase,
	private val loadCallIceUseCase: LoadCallIceUseCase,
	private val noteFacesUseCase: NoteFacesUseCase,
	private val readChatPhotoUseCase: ReadChatPhotoUseCase,
	private val readChatUseCase: ReadChatUseCase,
	private val outgoingRing: OutgoingRing,
	private val callBinding: CallBinding,
	private val router: CallsRouter,
	private val errorDelegate: ErrorDelegate,
) : BaseViewModel<PersonalCallState, PersonalCallIntent, Nothing>() {

	private var signalsJob: Job? = null
	private var callsJob: Job? = null

	override fun initState(): PersonalCallState = PersonalCallState.Initial

	override fun applyIntent(intent: PersonalCallIntent) {
		when (intent) {
			is PersonalCallIntent.Open -> handleOpen(
				chatId = intent.chatId,
				callId = intent.callId,
				incoming = intent.incoming,
				video = intent.video,
				accepted = intent.accepted,
			)
			is PersonalCallIntent.AllowMedia -> handleAllowMedia(intent.connection)
			is PersonalCallIntent.LoadIce -> handleLoadIce()
			is PersonalCallIntent.LoadFace -> handleLoadFace(intent.personId)
			is PersonalCallIntent.ToggleMicrophone -> handleToggleMicrophone()
			is PersonalCallIntent.ToggleCamera -> handleToggleCamera()
			is PersonalCallIntent.ToggleSpeaker -> handleToggleSpeaker()
			is PersonalCallIntent.AttachVideo -> handleAttachVideo(
				renderer = intent.renderer,
				remote = intent.remote,
			)
			is PersonalCallIntent.DetachVideo -> handleDetachVideo(intent.renderer)
			is PersonalCallIntent.UpdateCall -> handleUpdateCall(
				callId = intent.callId,
				phase = intent.phase,
			)
			is PersonalCallIntent.Phase -> handlePhase(intent.phase)
			is PersonalCallIntent.Outgoing -> handleOutgoing(intent.body)
			is PersonalCallIntent.ReceiveSignal -> handleReceiveSignal(intent.body)
			is PersonalCallIntent.RemoteVideoAvailable -> handleRemoteVideo()
			is PersonalCallIntent.Accepted -> handleAccepted()
			is PersonalCallIntent.Invite -> handleInvite()
			is PersonalCallIntent.PlayOutgoing -> handlePlayOutgoing()
			is PersonalCallIntent.StopOutgoing -> handleStopOutgoing()
			is PersonalCallIntent.Failed -> handleFailure(intent.error)
			is PersonalCallIntent.ShowError -> setState(PersonalCallState.Error(message = intent.message))
			is PersonalCallIntent.Finish -> handleFinish()
			is PersonalCallIntent.NavigateBack -> handleNavigateBack()
		}
	}

	private fun handleOpen(
		chatId: String,
		callId: String,
		incoming: Boolean,
		video: Boolean,
		accepted: Boolean,
	) {
		if (state.value != PersonalCallState.Initial) {
			return
		}
		if (chatId.isBlank()) {
			handleFinish()
			return
		}
		setState(
			PersonalCallState.Loading(
				chatId = chatId,
				incoming = incoming,
				video = video,
				accepted = accepted,
			),
		)
		if (callId.isNotBlank() && (incoming || accepted)) {
			handleInspectCall(callId)
		} else if (incoming || callId.isNotBlank()) {
			handleShowCall(callId)
		} else {
			handlePlace(chatId, video)
		}
		listenCalls()
	}

	private fun handleInspectCall(callId: String) {
		launchTry {
			val call = loadCallUseCase(callId)
			val loading = state.value as? PersonalCallState.Loading ?: return@launchTry
			val ringing = call.state == CallPhase.RINGING
			val acceptedLive = loading.accepted && call.state == CallPhase.ACCEPTED
			if (ringing || acceptedLive) {
				handleShowCall(callId)
				handleUpdateCall(callId = callId, phase = call.state)
			} else {
				handleFinish()
			}
		} catch ::handleFailure
	}

	private fun handlePlace(chatId: String, video: Boolean) {
		launchTry {
			val call = startCallUseCase(
				chatId,
				if (video) CallMedia.VIDEO else CallMedia.AUDIO,
			)
			handleUpdateCall(callId = call.callId, phase = call.state)
		} catch ::handleFailure
	}

	private fun listenSignals() {
		if (signalsJob?.isActive == true) {
			return
		}
		val current = state.value as? PersonalCallState.Content ?: return
		if (current.callId.isBlank()) {
			return
		}
		val call = SignalCall(callId = current.callId, chatId = current.chatId)
		signalsJob = launchTry {
			while (isActive) {
				loadSignalsUseCase(call).forEach(::handleReceiveSignal)
			}
		} catch ::handleFailure
	}

	private fun listenCalls() {
		if (callsJob?.isActive == true) {
			return
		}
		realtime.ensureStarted()
		callsJob = launchTry {
			realtime.calls.collect { notice ->
				val current = state.value as? PersonalCallState.Content ?: return@collect
				if (notice.chatId != current.chatId || notice.callId != current.callId) {
					return@collect
				}
				handleUpdateCall(callId = notice.callId, phase = notice.phase)
			}
		} catch ::handleFailure
	}

	private fun handleShowCall(callId: String) {
		val loading = state.value as? PersonalCallState.Loading ?: return
		val stage = when {
			loading.accepted -> RingStage.LIVE
			loading.incoming -> RingStage.INCOMING
			else -> RingStage.OUTGOING
		}
		setState(
			PersonalCallState.Content(
				callId = callId,
				stage = stage,
				connectedAt = if (loading.accepted) SystemClock.elapsedRealtime() else null,
				remoteVideo = false,
				muted = false,
				camera = loading.video,
				chatId = loading.chatId,
				incoming = loading.incoming,
				video = loading.video,
				invited = false,
				connection = null,
				photoId = "",
			),
		)
	}

	private fun handleUpdateCall(callId: String, phase: CallPhase?) {
		if (state.value is PersonalCallState.Loading) {
			handleShowCall(callId)
		}
		val current = state.value as? PersonalCallState.Content ?: return
		if (current.callId != callId || current.stage == RingStage.ENDED) {
			return
		}
		when (phase) {
			CallPhase.ACCEPTED -> handleAccepted()
			CallPhase.DECLINED, CallPhase.ENDED, CallPhase.MISSED -> handleFinish()
			CallPhase.RINGING, null -> return
		}
	}

	private fun handleLoadIce() {
		val current = state.value as? PersonalCallState.Content ?: return
		if (current.connection != null || current.stage != RingStage.LIVE) {
			return
		}
		launchTry {
			val relay = loadCallIceUseCase()
			val latest = state.value as? PersonalCallState.Content ?: return@launchTry
			if (latest.connection != null || latest.stage != RingStage.LIVE) {
				return@launchTry
			}
			handleAllowMedia(
				callBinding.open(
					video = latest.video,
					ice = relay,
					onSignal = ::handleOutgoing,
					onRemoteVideo = ::handleRemoteVideo,
				),
			)
		} catch ::handleFailure
	}

	private fun handleLoadFace(personId: String) {
		val current = state.value as? PersonalCallState.Content ?: return
		if (current.photoId.isNotEmpty()) {
			return
		}

		launchTry {
			val photoId = loadCallPhoto(current.chatId, personId)
			val latest = state.value as? PersonalCallState.Content ?: return@launchTry
			if (latest.chatId == current.chatId && latest.stage != RingStage.ENDED) {
				setState(latest.copy(photoId = photoId))
			}
		} catch { error ->
			errorDelegate.processNonBlockingError(error)
		}
	}

	private suspend fun loadCallPhoto(chatId: String, personId: String): String {
		if (personId.isNotEmpty()) {
			val personPhoto = noteFacesUseCase(listOf(personId))[personId].orEmpty()
			if (personPhoto.isNotEmpty()) {
				return personPhoto
			}
		}

		val chatPhoto = readChatPhotoUseCase(chatId)
		if (chatPhoto.isNotEmpty()) {
			return chatPhoto
		}

		val chat = readChatUseCase(chatId)
		if (personId.isNotEmpty() || chat.type != ChatType.DIRECT || chat.photoId.isNotEmpty()) {
			return chat.photoId
		}

		val chatPersonId = chat.personId.orEmpty()

		return noteFacesUseCase(listOf(chatPersonId))[chatPersonId].orEmpty()
	}

	private fun handleAllowMedia(connection: CallConnection) {
		val current = state.value as? PersonalCallState.Content ?: return
		if (current.stage != RingStage.LIVE || current.connection != null) {
			connection.stop()
			callBinding.close()
			return
		}
		setState(
			current.copy(
				connection = connection,
				muted = connection.muted,
				camera = connection.camera,
			),
		)
		listenSignals()
	}

	private fun handlePlayOutgoing() {
		outgoingRing.start()
	}

	private fun handleStopOutgoing() {
		outgoingRing.stop()
	}

	private fun handleInvite() {
		val current = state.value as? PersonalCallState.Content ?: return
		val connection = current.connection ?: return
		if (current.incoming || current.stage != RingStage.LIVE || current.invited) {
			return
		}
		setState(current.copy(invited = true))
		connection.invite()
	}

	private fun handleAccepted() {
		val current = state.value as? PersonalCallState.Content ?: return
		if (current.stage == RingStage.LIVE || current.stage == RingStage.ENDED) {
			return
		}
		setState(
			current.copy(
				stage = RingStage.LIVE,
				connectedAt = SystemClock.elapsedRealtime(),
			),
		)
	}

	private fun handleToggleMicrophone() {
		val current = state.value as? PersonalCallState.Content ?: return
		val connection = current.connection ?: return
		connection.setMuted(!connection.muted)
		setState(current.copy(muted = connection.muted))
	}

	private fun handleToggleCamera() {
		val current = state.value as? PersonalCallState.Content ?: return
		val connection = current.connection ?: return
		if (!current.video) {
			return
		}
		connection.setCamera(!connection.camera)
		setState(current.copy(camera = connection.camera))
	}

	private fun handleToggleSpeaker() {
		val connection = (state.value as? PersonalCallState.Content)?.connection ?: return
		connection.setSpeaker(!connection.speaker)
	}

	private fun handleAttachVideo(renderer: SurfaceViewRenderer, remote: Boolean) {
		(state.value as? PersonalCallState.Content)?.connection?.show(renderer, remote)
	}

	private fun handleDetachVideo(renderer: SurfaceViewRenderer) {
		(state.value as? PersonalCallState.Content)?.connection?.hide(renderer)
	}

	private fun handlePhase(phase: CallPhase) {
		val current = state.value as? PersonalCallState.Content ?: return
		if (current.callId.isEmpty()) {
			return
		}
		launchTry {
			updateCallUseCase(current.callId, phase)
			handleUpdateCall(callId = current.callId, phase = phase)
		} catch { error ->
			if (error.finishedCall()) {
				handleFinish()
			} else {
				handleFailure(error)
			}
		}
	}

	private fun handleOutgoing(body: String) {
		val current = state.value as? PersonalCallState.Content ?: return
		if (current.callId.isEmpty()) {
			return
		}
		launchTry {
			sendSignalUseCase(SignalCall(callId = current.callId, chatId = current.chatId), body)
		} catch ::handleFailure
	}

	private fun handleReceiveSignal(body: String) {
		(state.value as? PersonalCallState.Content)?.connection?.take(body)
	}

	private fun handleRemoteVideo() {
		val current = state.value as? PersonalCallState.Content ?: return
		setState(current.copy(remoteVideo = true))
	}

	private fun handleNavigateBack() {
		router.navigateBack()
	}

	private fun handleFinish() {
		val current = state.value as? PersonalCallState.Content
		if (current?.stage == RingStage.ENDED) {
			return
		}
		signalsJob?.cancel()
		signalsJob = null
		current?.connection?.stop()
		callBinding.close()
		setState(
			PersonalCallState.Content(
				callId = current?.callId.orEmpty(),
				stage = RingStage.ENDED,
				connectedAt = null,
				remoteVideo = false,
				muted = false,
				camera = false,
				chatId = current?.chatId.orEmpty(),
				incoming = current?.incoming ?: false,
				video = current?.video ?: false,
				invited = false,
				connection = null,
				photoId = "",
			),
		)
	}

	private fun handleFailure(error: Exception) {
		if (errorDelegate.processNonBlockingError(error) is NonBlockingErrorProcessResult.Handled) {
			return
		}
		setState(PersonalCallState.Error(message = error.userMessage()))
	}
}

private fun Exception.finishedCall(): Boolean =
	this is GatewayException && code == GatewayCode.CALL_FINISHED