package com.nmichail.meridian.features.calls.personal.presentation

import com.nmichail.meridian.features.calls.personal.presentation.compose.call.media.CallConnection
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import org.webrtc.SurfaceViewRenderer

sealed interface PersonalCallIntent {

	data class Open(
		val chatId: String,
		val callId: String,
		val incoming: Boolean,
		val video: Boolean,
		val accepted: Boolean,
	) : PersonalCallIntent

	data class AllowMedia(val connection: CallConnection) : PersonalCallIntent

	data object LoadIce : PersonalCallIntent

	data class LoadFace(val personId: String) : PersonalCallIntent

	data object ToggleMicrophone : PersonalCallIntent

	data object ToggleCamera : PersonalCallIntent

	data object ToggleSpeaker : PersonalCallIntent

	data class AttachVideo(
		val renderer: SurfaceViewRenderer,
		val remote: Boolean,
	) : PersonalCallIntent

	data class DetachVideo(val renderer: SurfaceViewRenderer) : PersonalCallIntent

	data class UpdateCall(
		val callId: String,
		val phase: CallPhase?,
	) : PersonalCallIntent

	data class Phase(val phase: CallPhase) : PersonalCallIntent

	data class Outgoing(val body: String) : PersonalCallIntent

	data class ReceiveSignal(val body: String) : PersonalCallIntent

	data object RemoteVideoAvailable : PersonalCallIntent

	data object Accepted : PersonalCallIntent

	data object Invite : PersonalCallIntent

	data object PlayOutgoing : PersonalCallIntent

	data object StopOutgoing : PersonalCallIntent

	data class Failed(val error: Exception) : PersonalCallIntent

	data class ShowError(val message: Int) : PersonalCallIntent

	data object Finish : PersonalCallIntent

	data object NavigateBack : PersonalCallIntent
}