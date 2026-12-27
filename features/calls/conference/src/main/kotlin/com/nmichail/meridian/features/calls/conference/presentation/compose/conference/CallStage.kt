package com.nmichail.meridian.features.calls.conference.presentation.compose.conference

import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.calls.conference.R
import com.nmichail.meridian.features.calls.conference.presentation.compose.media.CallControl
import com.nmichail.meridian.features.calls.conference.presentation.compose.media.LocalCallCapture
import com.nmichail.meridian.features.calls.conference.presentation.compose.media.WithCallCamera

@Composable
internal fun CallStage(onClose: () -> Unit) {
	WithCallCamera {
		val context = LocalContext.current
		val audio = remember(context) { context.getSystemService(AudioManager::class.java) }
		val capture = LocalCallCapture.current
		var muted by remember { mutableStateOf(false) }
		var camera by remember { mutableStateOf(true) }
		var speaker by remember { mutableStateOf(true) }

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
internal fun CallControls(
	modifier: Modifier,
	muted: Boolean,
	camera: Boolean,
	onMute: () -> Unit,
	onCamera: () -> Unit,
	onSpeaker: () -> Unit,
	onClose: () -> Unit,
	onMore: (() -> Unit)? = null,
	recording: Boolean = false,
) {
	Row(
		modifier = modifier
			.fillMaxWidth()
			.navigationBarsPadding()
			.padding(bottom = 12.dp),
		horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
	) {
		CallControl(
			icon = if (muted) {
				R.drawable.ic_call_mic_off
			} else {
				R.drawable.ic_call_mic_light
			},
			color = palette.callControl,
			size = 54.dp,
			onClick = onMute,
		)

		CallControl(
			icon = if (camera) {
				R.drawable.ic_call_video
			} else {
				R.drawable.ic_call_video_off
			},
			color = palette.callControl,
			size = 54.dp,
			onClick = onCamera,
		)

		CallControl(
			icon = R.drawable.ic_call_volume,
			color = palette.callControl,
			size = 54.dp,
			onClick = onSpeaker,
		)

		MoreControl(
			recording = recording,
			onMore = onMore,
		)

		CallControl(
			icon = R.drawable.ic_call_end,
			color = palette.callEnd,
			size = 54.dp,
			onClick = onClose,
		)
	}
}

@Composable
private fun MoreControl(
	recording: Boolean,
	onMore: (() -> Unit)?,
) {
	var open by remember { mutableStateOf(false) }

	Box {
		CallControl(
			icon = R.drawable.ic_call_more,
			color = palette.callControl,
			size = 54.dp,
			onClick = if (onMore == null) {
				null
			} else {
				{ open = true }
			},
		)

		if (onMore != null) {
			DropdownMenu(
				expanded = open,
				onDismissRequest = { open = false },
				containerColor = palette.surface,
				shape = RoundedCornerShape(14.dp),
			) {
				DropdownMenuItem(
					text = {
						Text(
							text = stringResource(
								if (recording) {
									R.string.calls_record_stop
								} else {
									R.string.calls_record_start
								},
							),
							style = MeridianType.bodyDefault,
							color = palette.textPrimary,
						)
					},
					onClick = {
						open = false
						onMore()
					},
				)
			}
		}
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