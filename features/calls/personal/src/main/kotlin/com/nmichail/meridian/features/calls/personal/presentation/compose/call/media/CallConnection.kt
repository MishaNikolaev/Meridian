package com.nmichail.meridian.features.calls.personal.presentation.compose.call.media

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaRecorder
import android.os.Build
import androidx.core.content.ContextCompat
import com.nmichail.meridian.features.calls.catalog.domain.entity.CallRelay
import kotlin.jvm.JvmName
import org.webrtc.AudioTrack
import org.webrtc.Camera2Enumerator
import org.webrtc.MediaStreamTrack
import org.webrtc.CameraVideoCapturer
import org.webrtc.DataChannel
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RendererCommon
import org.webrtc.RtpReceiver
import org.webrtc.RtpTransceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoTrack
import org.webrtc.audio.JavaAudioDeviceModule

class CallConnection(
	context: Context,
	private val video: Boolean,
	ice: CallRelay?,
	private val onSignal: (String) -> Unit,
	private val onRemoteVideo: () -> Unit,
) {
	private val main = ContextCompat.getMainExecutor(context)
	private val egl = EglBase.create()
	private val audioManager = context.getSystemService(AudioManager::class.java)
	private val restoredMode = audioManager.mode
	private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
		.setAudioAttributes(voiceAttributes())
		.build()

	private val factory: PeerConnectionFactory
	private val audioDevice: JavaAudioDeviceModule
	private val localAudio: AudioTrack
	private val capturer: CameraVideoCapturer?
	private val localVideo: VideoTrack?

	private var remoteVideo: VideoTrack? = null
	private var remoteView: SurfaceViewRenderer? = null
	private var localView: SurfaceViewRenderer? = null
	private var stopped = false
	private val pending = mutableListOf<IceCandidate>()
	private val receivedSignals = HashSet<String>()
	private var remoteReady = false
	private val pc: PeerConnection

	@set:JvmName("putMuted")
	var muted: Boolean = false
		private set
	@set:JvmName("putSpeaker")
	var speaker: Boolean = true
		private set
	@set:JvmName("putCamera")
	var camera: Boolean = video
		private set

	init {
		audioManager.requestAudioFocus(focus)
		audioManager.routeCallSpeaker(true)

		PeerConnectionFactory.initialize(
			PeerConnectionFactory.InitializationOptions
				.builder(context)
				.createInitializationOptions(),
		)
		audioDevice = JavaAudioDeviceModule.builder(context)
			.setAudioSource(MediaRecorder.AudioSource.VOICE_COMMUNICATION)
			.setAudioAttributes(voiceAttributes())
			.setUseHardwareAcousticEchoCanceler(false)
			.setUseHardwareNoiseSuppressor(false)
			.createAudioDeviceModule()
			.apply {
				setMicrophoneMute(false)
				setSpeakerMute(false)
			}
		factory = PeerConnectionFactory.builder()
			.setAudioDeviceModule(audioDevice)
			.setVideoEncoderFactory(DefaultVideoEncoderFactory(egl.eglBaseContext, true, true))
			.setVideoDecoderFactory(DefaultVideoDecoderFactory(egl.eglBaseContext))
			.createPeerConnectionFactory()

		localAudio = factory.createAudioTrack("audio", factory.createAudioSource(voiceConstraints()))
		localAudio.setEnabled(true)
		capturer = if (video) createCapturer(context) else null
		localVideo = capturer?.let { camera ->
			val source = factory.createVideoSource(false)
			camera.initialize(
				SurfaceTextureHelper.create("meridian-call", egl.eglBaseContext),
				context,
				source.capturerObserver,
			)
			camera.openPreview(width = 1280, height = 720, frames = 30)
			factory.createVideoTrack("local", source)
		}

		val config = PeerConnection.RTCConfiguration(buildIceServers(ice))
		config.sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
		config.continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
		config.enableIceGatheringOnAnyAddressPorts = true
		pc = checkNotNull(factory.createPeerConnection(config, Wire().peer()))
		pc.setAudioPlayout(true)
		pc.setAudioRecording(true)
		pc.addTrack(localAudio, listOf("call"))
		localVideo?.let { track ->
			track.setEnabled(true)
			pc.addTrack(track, listOf("call"))
		}
	}

	fun setMuted(on: Boolean) {
		if (muted == on) {
			return
		}
		muted = on
		localAudio.setEnabled(!on)
		audioDevice.setMicrophoneMute(on)
		pc.setAudioRecording(!on)
	}

	fun setCamera(on: Boolean) {
		val current = capturer ?: return
		if (camera == on) {
			return
		}
		camera = on
		localVideo?.setEnabled(on)
		if (on) {
			current.openPreview(width = 1280, height = 720, frames = 30)
		} else {
			current.stopCapture()
		}
	}

	fun setSpeaker(on: Boolean) {
		if (speaker == on) {
			return
		}
		speaker = on
		audioManager.routeCallSpeaker(on)
	}

	fun show(renderer: SurfaceViewRenderer, remote: Boolean) {
		renderer.init(egl.eglBaseContext, null)
		renderer.setMirror(!remote)
		renderer.setZOrderMediaOverlay(!remote)
		renderer.setEnableHardwareScaler(true)
		renderer.setScalingType(RendererCommon.ScalingType.SCALE_ASPECT_FILL)

		if (remote) {
			remoteView = renderer
			remoteVideo?.addSink(renderer)
		} else {
			localView = renderer
			localVideo?.addSink(renderer)
		}
	}

	fun hide(renderer: SurfaceViewRenderer) {
		if (remoteView === renderer) {
			remoteView = null
		}
		if (localView === renderer) {
			localView = null
		}

		localVideo?.removeSink(renderer)
		remoteVideo?.removeSink(renderer)
		renderer.release()
	}

	fun invite() {
		pc.createOffer(Wire().created("offer"), mediaConstraints(video))
	}

	fun take(body: String) {
		if (body in receivedSignals || !body.contains('\n')) {
			return
		}
		val kind = body.substringBefore('\n')
		val rest = body.substringAfter('\n')
		fun addPendingCandidates() {
			pending.forEach { pc.addIceCandidate(it) }
			pending.clear()
		}
		when (kind) {
			"offer" -> {
				if (pc.signalingState() != PeerConnection.SignalingState.STABLE) {
					return
				}
				receivedSignals.add(body)
				pc.setRemoteDescription(
					Wire().applied {
						remoteReady = true
						addPendingCandidates()
						pc.createAnswer(Wire().created("answer"), mediaConstraints(video))
					},
					SessionDescription(SessionDescription.Type.OFFER, rest),
				)
			}
			"answer" -> {
				if (pc.signalingState() != PeerConnection.SignalingState.HAVE_LOCAL_OFFER) {
					return
				}
				receivedSignals.add(body)
				pc.setRemoteDescription(
					Wire().applied {
						remoteReady = true
						addPendingCandidates()
					},
					SessionDescription(SessionDescription.Type.ANSWER, rest),
				)
			}
			"ice" -> {
				receivedSignals.add(body)
				addIce(rest)
			}
		}
	}

	private fun publish(body: String) {
		if (!stopped) {
			onSignal(body)
		}
	}

	fun stop() {
		if (stopped) {
			return
		}
		stopped = true

		remoteView?.let(::hide)
		localView?.let(::hide)

		capturer?.stopCapture()
		capturer?.dispose()
		pc.dispose()
		localVideo?.dispose()
		factory.dispose()
		audioDevice.release()
		egl.release()

		audioManager.abandonAudioFocusRequest(focus)
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			audioManager.clearCommunicationDevice()
		} else {
			audioManager.isSpeakerphoneOn = false
		}
		audioManager.mode = restoredMode
	}

	@Suppress("MagicNumber")
	private fun addIce(rest: String) {
		val lines = rest.split('\n', limit = 3)
		if (lines.size < 3) {
			return
		}
		val index = lines[1].toIntOrNull() ?: return
		val candidate = IceCandidate(lines[0], index, lines[2])
		if (remoteReady) {
			pc.addIceCandidate(candidate)
		} else {
			pending.add(candidate)
		}
	}

	private inner class Wire {
	fun created(kind: String) = object : SdpObserver {
		override fun onCreateSuccess(description: SessionDescription) {
			pc.setLocalDescription(
				applied {
					publish("$kind\n${description.description}")
				},
				description,
			)
		}
		override fun onSetSuccess() = Unit
		override fun onCreateFailure(error: String) = Unit
		override fun onSetFailure(error: String) = Unit
	}

	fun applied(onOk: () -> Unit) = object : SdpObserver {
		override fun onCreateSuccess(description: SessionDescription) = Unit
		override fun onSetSuccess() {
			main.execute {
				if (!stopped) {
					onOk()
				}
			}
		}
		override fun onCreateFailure(error: String) = Unit
		override fun onSetFailure(error: String) = Unit
	}

	fun peer() = object : PeerConnection.Observer {
		fun hand(body: String) {
			publish(body)
		}
		override fun onSignalingChange(state: PeerConnection.SignalingState) = Unit
		override fun onIceConnectionChange(state: PeerConnection.IceConnectionState) {
			val connected = state == PeerConnection.IceConnectionState.CONNECTED ||
				state == PeerConnection.IceConnectionState.COMPLETED
			if (!connected) {
				return
			}
			main.execute {
				audioManager.routeCallSpeaker(speaker)
				pc.setAudioPlayout(true)
				pc.setAudioRecording(!muted)
			}
		}
		override fun onIceConnectionReceivingChange(receiving: Boolean) = Unit
		override fun onIceGatheringChange(state: PeerConnection.IceGatheringState) = Unit
		override fun onIceCandidate(candidate: IceCandidate) {
			hand("ice\n${candidate.sdpMid.orEmpty()}\n${candidate.sdpMLineIndex}\n${candidate.sdp}")
		}
		override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>) = Unit
		override fun onAddStream(stream: MediaStream) = Unit
		override fun onRemoveStream(stream: MediaStream) = Unit
		override fun onDataChannel(channel: DataChannel) = Unit
		override fun onRenegotiationNeeded() = Unit
		override fun onAddTrack(receiver: RtpReceiver, streams: Array<out MediaStream>) {
			accept(receiver.track())
		}
		override fun onTrack(transceiver: RtpTransceiver) {
			accept(transceiver.receiver.track())
		}

		private fun accept(track: MediaStreamTrack?) {
			when (track) {
				is AudioTrack -> main.execute {
					if (stopped) {
						return@execute
					}
					track.setEnabled(true)
					track.setVolume(FULL_VOLUME)
					audioDevice.setSpeakerMute(false)
					audioDevice.setMicrophoneMute(muted)
					pc.setAudioPlayout(true)
					pc.setAudioRecording(!muted)
					audioManager.routeCallSpeaker(speaker)
				}
				is VideoTrack -> main.execute {
					if (stopped || remoteVideo === track) {
						return@execute
					}
					track.setEnabled(true)
					remoteVideo = track
					remoteView?.let { view -> track.addSink(view) }
					onRemoteVideo()
				}
				else -> Unit
			}
		}
	}
	}
}

private const val FULL_VOLUME = 1.0

private fun AudioManager.routeCallSpeaker(on: Boolean) {
	mode = AudioManager.MODE_IN_COMMUNICATION
	if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
		val wanted = if (on) {
			AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
		} else {
			AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
		}
		val device = availableCommunicationDevices.firstOrNull { it.type == wanted }
		val routed = device != null && setCommunicationDevice(device)
		if (!routed) {
			clearCommunicationDevice()
		}
	}
	isSpeakerphoneOn = on
	if (getStreamVolume(AudioManager.STREAM_VOICE_CALL) == 0) {
		setStreamVolume(
			AudioManager.STREAM_VOICE_CALL,
			getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL) / 2,
			0,
		)
	}
}

private fun voiceConstraints(): MediaConstraints = MediaConstraints().apply {
	mandatory.add(MediaConstraints.KeyValuePair("googEchoCancellation", "true"))
	mandatory.add(MediaConstraints.KeyValuePair("googAutoGainControl", "true"))
	mandatory.add(MediaConstraints.KeyValuePair("googNoiseSuppression", "true"))
}

private fun voiceAttributes(): AudioAttributes = AudioAttributes.Builder()
	.setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
	.setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
	.build()

private fun createCapturer(context: Context): CameraVideoCapturer? {
	val cameras = Camera2Enumerator(context)
	val cameraName = cameras.deviceNames.firstOrNull(cameras::isFrontFacing)
		?: cameras.deviceNames.firstOrNull()
	return cameraName?.let { cameras.createCapturer(it, null) }
}

private fun buildIceServers(ice: CallRelay?): List<PeerConnection.IceServer> = buildList {
	val stun = ice?.stunServer.orEmpty().ifBlank { "stun:stun.l.google.com:19302" }
	add(PeerConnection.IceServer.builder(stun).createIceServer())
	if (ice != null && ice.turnServer.isNotBlank()) {
		add(
			PeerConnection.IceServer.builder(ice.turnServer)
				.setUsername(ice.username)
				.setPassword(ice.password)
				.createIceServer(),
		)
	}
}

private fun mediaConstraints(video: Boolean): MediaConstraints = MediaConstraints().apply {
	mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
	if (video) {
		mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"))
	}
}

private fun CameraVideoCapturer.openPreview(width: Int, height: Int, frames: Int) {
	startCapture(width, height, frames)
}