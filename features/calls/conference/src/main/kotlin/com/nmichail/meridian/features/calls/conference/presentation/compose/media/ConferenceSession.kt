package com.nmichail.meridian.features.calls.conference.presentation.compose.media

import android.content.Context
import android.os.SystemClock
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceMedia
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceParticipant
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceVideo
import com.nmichail.meridian.features.calls.conference.domain.usecase.JoinConferenceUseCase
import com.twilio.audioswitch.AudioDevice
import io.livekit.android.ConnectOptions
import io.livekit.android.LiveKit
import io.livekit.android.RoomOptions
import io.livekit.android.audio.AudioSwitchHandler
import io.livekit.android.events.RoomEvent
import io.livekit.android.room.Room
import io.livekit.android.room.participant.AudioTrackPublishDefaults
import io.livekit.android.room.participant.Participant
import io.livekit.android.room.participant.VideoTrackPublishDefaults
import io.livekit.android.room.track.LocalVideoTrackOptions
import io.livekit.android.room.track.Track
import io.livekit.android.room.track.VideoEncoding
import io.livekit.android.room.track.VideoPreset169
import io.livekit.android.room.track.VideoTrack
import io.livekit.android.util.flow
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.consumeEach
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

class ConferenceSession(
	context: Context,
	private val joinConferenceUseCase: JoinConferenceUseCase,
) {

	private companion object {
		const val CONNECT_MS = 20_000L
	}

	private val room = LiveKit.create(
		context,
		options = RoomOptions(
			adaptiveStream = false,
			dynacast = false,
			videoTrackCaptureDefaults = LocalVideoTrackOptions(
				captureParams = VideoPreset169.H1080.capture,
			),
			videoTrackPublishDefaults = VideoTrackPublishDefaults(
				videoEncoding = VideoEncoding(maxBitrate = 8_000_000, maxFps = 30),
				simulcast = false,
			),
			audioTrackPublishDefaults = AudioTrackPublishDefaults(
				audioBitrate = 128_000,
				dtx = false,
				red = true,
			),
		),
	)

	fun connect(
		code: String,
		microphone: Boolean,
		camera: Boolean,
		title: String = "",
		photo: String = "",
	): Flow<ConferenceMedia> = flow {
		val access = joinConferenceUseCase(code, title, photo)
		try {
			try {
				withTimeout(CONNECT_MS) {
					room.connect(
						url = access.url,
						token = access.token,
						options = ConnectOptions(autoSubscribe = true),
					)

					val state = room::state.flow.first { current ->
						current == Room.State.CONNECTED || current == Room.State.DISCONNECTED
					}
					check(state == Room.State.CONNECTED) { "Conference media connection did not become ready" }
				}
			} catch (_: TimeoutCancellationException) {
				error("Conference media connection timed out")
			}
			if (microphone) {
				room.localParticipant.setMicrophoneEnabled(true)
			}

			if (camera) {
				room.localParticipant.setCameraEnabled(true)
			}

			val connectedAt = SystemClock.elapsedRealtime()
			val named = access.title.ifBlank { title }
			val picture = access.photo.ifBlank { photo }
			val opening = room.readMedia(connectedAt, named, picture)
			emit(opening)
			watch(opening, connectedAt, named, picture) { media -> emit(media) }
			error("Conference disconnected")
		} finally {
			room.disconnect()
			room.release()
		}
	}

	suspend fun toggleMicrophone() {
		val participant = room.localParticipant
		check(participant.setMicrophoneEnabled(!participant.isMicrophoneEnabled)) {
			"Could not change the conference microphone state"
		}
	}

	suspend fun toggleCamera() {
		val participant = room.localParticipant
		participant.setCameraEnabled(!participant.isCameraEnabled)
	}

	fun toggleSpeaker() {
		val audio = room.audioHandler as? AudioSwitchHandler ?: return
		val device = if (audio.selectedAudioDevice is AudioDevice.Speakerphone) {
			audio.availableAudioDevices.firstOrNull { it is AudioDevice.Earpiece }
		} else {
			audio.availableAudioDevices.firstOrNull { it is AudioDevice.Speakerphone }
		}
		device?.let(audio::selectDevice)
	}

	private suspend fun watch(
		opening: ConferenceMedia,
		connectedAt: Long,
		title: String,
		photo: String,
		send: suspend (ConferenceMedia) -> Unit,
	) {
		var media = opening
		coroutineScope {
			val pulses = Channel<Unit>(Channel.CONFLATED)
			val ticker = launch {
				while (isActive) {
					delay(timeMillis = 1000)
					pulses.trySend(Unit)
				}
			}
			launch {
				room.events.events
					.takeWhile { event -> event !is RoomEvent.Disconnected }
					.collect { pulses.trySend(Unit) }
				ticker.cancel()
				pulses.close()
			}
			pulses.consumeEach {
				val next = room.readMedia(connectedAt, title, photo)
				if (next != media) {
					media = next
					send(next)
				}
			}
		}
	}

	private fun Room.readMedia(connectedAt: Long, title: String, photo: String): ConferenceMedia {
		val localVideo = localParticipant.loadVideo(this, mirror = true)
		return ConferenceMedia(
			connectedAt = connectedAt,
			localVideo = localVideo,
			microphone = localParticipant.isMicrophoneEnabled,
			camera = localParticipant.isCameraEnabled || localVideo != null,
			speaking = localParticipant.isSpeaking,
			participants = remoteParticipants.map { (identity, participant) ->
				ConferenceParticipant(
					userId = identity.value,
					video = participant.loadVideo(this, mirror = false),
					speaking = participant.isSpeaking,
				)
			},
			title = title,
			photo = photo,
		)
	}

	private fun Participant.loadVideo(session: Room, mirror: Boolean): ConferenceVideo? {
		val publication = getTrackPublication(Track.Source.CAMERA) ?: return null
		val track = publication.track as? VideoTrack ?: return null
		if (publication.muted) {
			return null
		}
		return ConferenceVideo(
			session = session,
			track = track,
			mirror = mirror,
		)
	}
}