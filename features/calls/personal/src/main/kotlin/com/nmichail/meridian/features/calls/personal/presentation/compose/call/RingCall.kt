package com.nmichail.meridian.features.calls.personal.presentation.compose.call

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.calls.catalog.R
import com.nmichail.meridian.features.calls.catalog.presentation.compose.media.CallControl
import com.nmichail.meridian.features.calls.catalog.presentation.compose.media.CallPicture
import com.nmichail.meridian.features.calls.catalog.presentation.compose.media.callTime
import com.nmichail.meridian.features.calls.catalog.presentation.compose.media.rememberLiveSeconds
import com.nmichail.meridian.features.calls.personal.presentation.PersonalCallIntent
import com.nmichail.meridian.features.calls.personal.presentation.PersonalCallState
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.calls.domain.entity.RingStage

@Composable
fun RingCall(
	state: PersonalCallState.Content,
	name: String,
	userId: String,
	onStage: (CallPhase) -> Unit,
	onIntent: (PersonalCallIntent) -> Unit,
) {
	val stage = state.stage
	val video = state.video
	val showVideo = state.connection != null && video && stage != RingStage.INCOMING &&
		(state.camera || state.remoteVideo)
	val remote = state.remoteVideo
	val note = if (showVideo) Color.White else palette.textSecondary
	val elapsed = rememberLiveSeconds(state.connectedAt)

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(if (showVideo) Color.Black else palette.page),
	) {
		if (showVideo) {
			RingVideo(remote = remote, local = state.camera, onIntent = onIntent)
		}
		Column(
			modifier = Modifier
				.fillMaxSize()
				.statusBarsPadding()
				.navigationBarsPadding(),
			horizontalAlignment = Alignment.CenterHorizontally,
		) {
			Text(
				text = if (stage == RingStage.LIVE) callTime(elapsed) else stage.label(),
				style = MeridianType.captionSmall,
				color = note,
				modifier = Modifier.padding(top = 28.dp),
			)
			if (!showVideo) {
				CallFace(name = name, userId = userId, pulse = stage != RingStage.LIVE)
				Text(
					text = name,
					style = MeridianType.titleCard,
					color = palette.textPrimary,
					modifier = Modifier.padding(top = 16.dp),
				)
			}
			Box(modifier = Modifier.weight(1f))
			RingActions(
				stage = stage,
				video = video,
				muted = state.muted,
				camera = state.camera,
				onStage = onStage,
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun BoxScope.RingVideo(
	remote: Boolean,
	local: Boolean,
	onIntent: (PersonalCallIntent) -> Unit,
) {
	if (remote) {
		RingPicture(
			remote = true,
			modifier = Modifier.fillMaxSize(),
			onIntent = onIntent,
		)
		if (local) {
			RingPicture(
				remote = false,
				onIntent = onIntent,
				modifier = Modifier
					.align(Alignment.TopEnd)
					.padding(top = 48.dp, end = 16.dp)
					.size(width = 112.dp, height = 160.dp),
			)
		}
	} else if (local) {
		RingPicture(
			remote = false,
			modifier = Modifier.fillMaxSize(),
			onIntent = onIntent,
		)
	}
}

@Composable
private fun RingPicture(
	remote: Boolean,
	modifier: Modifier,
	onIntent: (PersonalCallIntent) -> Unit,
) {
	CallPicture(
		modifier = modifier,
		onAttach = { renderer ->
			onIntent(PersonalCallIntent.AttachVideo(renderer = renderer, remote = remote))
		},
		onDetach = { renderer ->
			onIntent(PersonalCallIntent.DetachVideo(renderer))
		},
	)
}

@Composable
private fun CallFace(name: String, userId: String, pulse: Boolean) {
	Box(
		modifier = Modifier
			.padding(top = 28.dp)
			.size(232.dp),
		contentAlignment = Alignment.Center,
	) {
		if (pulse) {
			RingPulse()
		}
		PhotoFace(
			name = name,
			userId = userId,
			size = 140.dp,
			style = MeridianType.titleCard,
		)
	}
}

@Composable
private fun RingStage.label(): String = when (this) {
	RingStage.OUTGOING -> stringResource(R.string.calls_outgoing)
	RingStage.INCOMING -> stringResource(R.string.calls_incoming)
	RingStage.LIVE -> stringResource(R.string.calls_talking)
	RingStage.ENDED -> ""
}

@Composable
private fun CameraControl(camera: Boolean, onIntent: (PersonalCallIntent) -> Unit) {
	CallControl(
		icon = if (camera) R.drawable.ic_call_video else R.drawable.ic_call_video_off,
		color = palette.callControl,
		size = 64.dp,
		onClick = { onIntent(PersonalCallIntent.ToggleCamera) },
	)
}

@Composable
private fun RingActions(
	stage: RingStage,
	video: Boolean,
	muted: Boolean,
	camera: Boolean,
	onStage: (CallPhase) -> Unit,
	onIntent: (PersonalCallIntent) -> Unit,
) {
	Row(
		modifier = Modifier.padding(bottom = 36.dp),
		horizontalArrangement = Arrangement.spacedBy(28.dp),
	) {
		when (stage) {
			RingStage.INCOMING -> {
				CallControl(R.drawable.ic_call_end, palette.callEnd, 64.dp) {
					onStage(CallPhase.DECLINED)
				}
				CallControl(R.drawable.ic_call_answer, palette.callAnswer, 64.dp) {
					onStage(CallPhase.ACCEPTED)
				}
			}
			RingStage.OUTGOING -> CallControl(R.drawable.ic_call_end, palette.callEnd, 64.dp) {
				onStage(CallPhase.ENDED)
			}
			RingStage.LIVE -> {
				CallControl(
					icon = if (muted) {
						R.drawable.ic_call_mic_off
					} else {
						R.drawable.ic_call_mic_light
					},
					color = palette.callControl,
					size = 64.dp,
					onClick = {
						onIntent(PersonalCallIntent.ToggleMicrophone)
					},
				)
				if (video) {
					CameraControl(camera = camera, onIntent = onIntent)
				}
				CallControl(
					icon = R.drawable.ic_call_volume,
					color = palette.callControl,
					size = 64.dp,
					onClick = {
						onIntent(PersonalCallIntent.ToggleSpeaker)
					},
				)
				CallControl(R.drawable.ic_call_end, palette.callEnd, 64.dp) {
					onStage(CallPhase.ENDED)
				}
			}
			RingStage.ENDED -> {}
		}
	}
}