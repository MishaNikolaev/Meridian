package com.nmichail.meridian.features.calls.catalog.presentation.compose.conference

import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.calls.catalog.R
import com.nmichail.meridian.features.calls.catalog.presentation.compose.media.LocalCallCapture
import com.nmichail.meridian.features.calls.catalog.presentation.compose.media.WithCallCamera
import com.nmichail.meridian.features.calls.catalog.presentation.compose.media.callTime
import com.nmichail.meridian.features.calls.catalog.presentation.compose.media.rememberStageSeconds

internal enum class LiveCall {
	Solo,
	Meeting,
}

@Composable
fun ConferenceRoom(title: String, profilePhoto: PersonPhoto?, onClose: () -> Unit) {
	CallStage(kind = LiveCall.Meeting, title = title, profilePhoto = profilePhoto, onClose = onClose)
}

@Composable
internal fun CallStage(
	kind: LiveCall,
	title: String,
	profilePhoto: PersonPhoto?,
	onClose: () -> Unit,
) {
	WithCallCamera {
		val context = LocalContext.current
		val audio = remember(context) { context.getSystemService(AudioManager::class.java) }
		val capture = LocalCallCapture.current
		var muted by remember { mutableStateOf(false) }
		var camera by remember { mutableStateOf(true) }
		var speaker by remember { mutableStateOf(true) }
		val speaking = rememberSpeaking(active = !muted)
		val meeting = title.ifBlank { stringResource(R.string.calls_live_title) }

		DisposableEffect(audio) {
			routeSpeaker(audio, true)
			onDispose {
				audio?.mode = AudioManager.MODE_NORMAL
				audio?.isSpeakerphoneOn = false
			}
		}
		Box(
			modifier = Modifier
				.fillMaxSize()
				.background(palette.page),
		) {
			when (kind) {
				LiveCall.Solo -> SoloStage(
					modifier = Modifier.fillMaxSize().padding(bottom = 84.dp),
					name = stringResource(R.string.calls_solo_name),
					speaking = speaking,
					muted = muted,
					camera = camera,
				)
				LiveCall.Meeting -> MeetingStage(
					title = meeting,
					profilePhoto = profilePhoto,
					camera = camera && capture != null,
				)
			}
			CallControls(
				modifier = Modifier.align(Alignment.BottomCenter),
				muted = muted,
				camera = camera,
				onMute = { muted = !muted },
				onCamera = {
					val next = !camera
					camera = next
					capture?.setCamera(next)
				},
				onSpeaker = {
					val next = !speaker
					speaker = next
					routeSpeaker(audio, next)
				},
				onClose = onClose,
			)
		}
	}
}

@Composable
private fun SoloStage(
	modifier: Modifier,
	name: String,
	speaking: Boolean,
	muted: Boolean,
	camera: Boolean,
) {
	val seconds = rememberStageSeconds()
	Column(
		modifier = modifier.padding(horizontal = 16.dp),
	) {
		Row(
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(10.dp),
		) {
			Image(
				painter = painterResource(R.drawable.ic_call_down),
				contentDescription = null,
				modifier = Modifier.size(22.dp),
			)
			Column {
				Text(
					text = name,
					style = MeridianType.bodyDefault,
					color = palette.textPrimary,
				)

				Text(
					text = callTime(seconds),
					style = MeridianType.captionSmall,
					color = palette.textSecondary,
				)
			}
		}
		Box(
			modifier = Modifier
				.padding(top = 12.dp)
				.fillMaxWidth()
				.weight(1f),
		) {
			FaceTile(
				face = FacePreview(name, R.drawable.call_preview_solo),
				modifier = Modifier.fillMaxSize(),
			)

			SelfPreview(
				speaking = speaking && !muted,
				camera = camera,
				modifier = Modifier
					.align(Alignment.BottomEnd)
					.padding(12.dp)
					.size(width = 92.dp, height = 124.dp),
			)
		}
	}
}

@Composable
private fun MeetingStage(
	title: String,
	profilePhoto: PersonPhoto?,
	camera: Boolean,
) {
	val seconds = rememberStageSeconds()
	Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		if (camera) {
			CallVideo(modifier = Modifier.fillMaxSize(), crop = true)
		} else {
			ConferenceProfile(profilePhoto)
		}
		Column(
			modifier = Modifier
				.align(Alignment.TopStart)
				.padding(16.dp)
				.clip(RoundedCornerShape(12.dp))
				.background(palette.captionScrim)
				.padding(horizontal = 12.dp, vertical = 8.dp),
		) {
			Text(text = title, style = MeridianType.bodyName, color = Color.White)
			Text(
				text = stringResource(R.string.calls_live_meta, callTime(seconds)),
				style = MeridianType.captionSmall,
				color = Color.White,
			)
		}
	}
}

@Composable
private fun ConferenceProfile(profilePhoto: PersonPhoto?) {
	val name = profilePhoto?.name.orEmpty()
	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(12.dp),
	) {
		PhotoFace(
			name = name,
			photoId = profilePhoto?.photoId.orEmpty(),
			size = 140.dp,
		)
		if (name.isNotBlank()) {
			Text(text = name, style = MeridianType.bodyName, color = palette.textPrimary)
		}
	}
}

@Composable
private fun CallControls(
	modifier: Modifier,
	muted: Boolean,
	camera: Boolean,
	onMute: () -> Unit,
	onCamera: () -> Unit,
	onSpeaker: () -> Unit,
	onClose: () -> Unit,
) {
	Row(
		modifier = modifier
			.fillMaxWidth()
			.navigationBarsPadding()
			.padding(bottom = 12.dp),
		horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
	) {
		Control(
			icon = if (muted) {
				R.drawable.ic_call_mic_off
			} else {
				R.drawable.ic_call_mic_light
			},
			color = Color.Gray,
			onClick = onMute,
		)
		Control(
			icon = if (camera) {
				R.drawable.ic_call_video
			} else {
				R.drawable.ic_call_video_off
			},
			color = Color.Gray,
			onClick = onCamera,
		)
		Control(
			icon = R.drawable.ic_call_volume,
			color = Color.Gray,
			onClick = onSpeaker,
		)
		Control(
			icon = R.drawable.ic_call_more,
			color = Color.Gray,
		)
		Control(
			icon = R.drawable.ic_call_end,
			color = Color(color = 0xFFEF4444),
			onClick = onClose,
		)
	}
}

@Composable
private fun Control(icon: Int, color: Color, onClick: () -> Unit = {}) {
	Box(
		modifier = Modifier
			.size(54.dp)
			.clip(CircleShape)
			.background(color)
			.clickable(onClick = onClick),
		contentAlignment = Alignment.Center,
	) {
		Image(
			painter = painterResource(icon),
			contentDescription = null,
			colorFilter = ColorFilter.tint(Color.White),
			modifier = Modifier.size(24.dp),
		)
	}
}

private fun routeSpeaker(audio: AudioManager?, on: Boolean) {
	val manager = audio ?: return
	manager.mode = AudioManager.MODE_IN_COMMUNICATION
	if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
		val wanted = if (on) {
			AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
		} else {
			AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
		}
		manager.availableCommunicationDevices
			.firstOrNull { device -> device.type == wanted }
			?.let(manager::setCommunicationDevice)
	}
	manager.isSpeakerphoneOn = on
}