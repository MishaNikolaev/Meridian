package com.nmichail.meridian.features.calls.conference.presentation.compose.conference

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LiveData
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.photopicker.domain.entity.PersonPhoto
import com.nmichail.meridian.component.ui.effect.LiveDataEffect
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.calls.conference.R
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceVideo
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceEvent
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceIntent
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceState
import com.nmichail.meridian.features.calls.conference.presentation.compose.media.callTime
import com.nmichail.meridian.features.calls.conference.presentation.compose.media.rememberLiveSeconds

@Composable
fun ConferenceScreen(
	state: ConferenceState,
	event: LiveData<ConferenceEvent>,
	onIntent: (ConferenceIntent) -> Unit,
	onFinished: () -> Unit,
) {
	val permissions = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.RequestMultiplePermissions(),
	) { grants ->
		onIntent(
			ConferenceIntent.Connect(
				microphone = grants[Manifest.permission.RECORD_AUDIO] == true,
				camera = grants[Manifest.permission.CAMERA] == true,
			),
		)
	}

	LiveDataEffect(event) { ended ->
		when (ended) {
			ConferenceEvent.Permissions -> permissions.launch(
				arrayOf(
					Manifest.permission.RECORD_AUDIO,
					Manifest.permission.CAMERA,
				),
			)
			ConferenceEvent.Finished -> onFinished()
		}
	}

	when (state) {
		ConferenceState.Initial, is ConferenceState.Loading -> Unit

		is ConferenceState.Error -> Box(
			modifier = Modifier.fillMaxSize(),
			contentAlignment = Alignment.Center,
		) {
			Text(
				text = stringResource(state.message),
				style = MeridianType.bodyDefault,
				color = palette.textSecondary,
				textAlign = TextAlign.Center,
				modifier = Modifier.padding(horizontal = 32.dp),
			)
		}

		is ConferenceState.Content -> if (!state.minimized) {
			ConferenceRoom(state = state, onIntent = onIntent)
		}
	}
}

@Composable
private fun ConferenceRoom(
	state: ConferenceState.Content,
	onIntent: (ConferenceIntent) -> Unit,
) {
	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		ConferencePictures(state = state)

		ConferenceHeader(
			state = state,
			modifier = Modifier.align(Alignment.TopStart).padding(end = 72.dp),
		)

		MinimizeConferenceButton(
			modifier = Modifier.align(Alignment.TopEnd),
			onClick = { onIntent(ConferenceIntent.Minimize) },
		)

		CallControls(
			modifier = Modifier.align(Alignment.BottomCenter),
			muted = state.media.microphone != true,
			camera = state.media.camera,
			onMute = {
				onIntent(ConferenceIntent.ToggleMicrophone)
			},
			onCamera = {
				onIntent(ConferenceIntent.ToggleCamera)
			},
			onSpeaker = {
				onIntent(ConferenceIntent.ToggleSpeaker)
			},
			onClose = {
				onIntent(ConferenceIntent.End)
			},
		)
	}
}

@Composable
private fun MinimizeConferenceButton(modifier: Modifier, onClick: () -> Unit) {
	IconButton(
		onClick = onClick,
		modifier = modifier
			.padding(16.dp)
			.clip(RoundedCornerShape(12.dp))
			.background(palette.captionScrim),
	) {
		Image(
			painter = painterResource(R.drawable.ic_call_minimize),
			contentDescription = stringResource(R.string.calls_conference_minimize),
			colorFilter = ColorFilter.tint(Color.White),
			modifier = Modifier.size(20.dp),
		)
	}
}

@Composable
private fun ConferencePictures(state: ConferenceState.Content) {
	val participants = state.media.participants
	val main = participants.firstOrNull()
	Box(modifier = Modifier.fillMaxSize()) {
		ConferencePicture(
			video = if (main == null) state.media.localVideo else main.video,
			profile = if (main == null) {
				state.profile
			} else {
				state.participantProfiles[main.userId]
			},
			modifier = Modifier.fillMaxSize(),
			compact = false,
		)

		if (main != null) {
			LazyRow(
				modifier = Modifier
					.align(Alignment.BottomEnd)
					.padding(start = 12.dp, end = 12.dp, bottom = 96.dp),
				horizontalArrangement = Arrangement.spacedBy(8.dp),
			) {
				item {
					ConferencePicture(
						video = state.media.localVideo,
						profile = state.profile,
						modifier = Modifier.size(width = 104.dp, height = 132.dp),
						compact = true,
					)
				}

				items(participants.drop(1), key = { it.userId }) { participant ->
					ConferencePicture(
						video = participant.video,
						profile = state.participantProfiles[participant.userId],
						modifier = Modifier.size(width = 104.dp, height = 132.dp),
						compact = true,
					)
				}
			}
		}
	}
}

@Composable
private fun ConferenceHeader(
	state: ConferenceState.Content,
	modifier: Modifier,
) {
	val media = state.media
	Column(
		modifier = modifier
			.padding(16.dp)
			.clip(RoundedCornerShape(12.dp))
			.background(palette.captionScrim)
			.padding(horizontal = 12.dp, vertical = 8.dp),
	) {
		Text(
			text = state.title.ifBlank { stringResource(R.string.calls_live_title) },
			style = MeridianType.bodyName,
			color = Color.White,
		)

		val count = media.participants.size + 1
		val duration = callTime(rememberLiveSeconds(media.connectedAt))
		val label = pluralStringResource(
			R.plurals.calls_conference_participants,
			count,
			count,
		)
		val details = stringResource(R.string.calls_live_meta, duration, label)

		Text(
			text = details,
			style = MeridianType.captionSmall,
			color = Color.White,
		)
	}
}

@Composable
internal fun ConferencePicture(
	video: ConferenceVideo?,
	profile: PersonPhoto?,
	modifier: Modifier,
	compact: Boolean,
) {
	val frame = if (compact) {
		modifier
			.clip(RoundedCornerShape(16.dp))
			.background(palette.surface)
	} else {
		modifier
	}

	val name = profile?.name.orEmpty()
	Box(frame, contentAlignment = Alignment.Center) {
		if (video != null) {
			key(video) {
				AndroidView(
					factory = video::attach,
					onRelease = video::detach,
					modifier = Modifier.fillMaxSize(),
				)
			}
		} else {
			Column(
				modifier = Modifier.padding(8.dp),
				horizontalAlignment = Alignment.CenterHorizontally,
				verticalArrangement = Arrangement.spacedBy(8.dp),
			) {
				PhotoFace(
					name = name,
					photoId = profile?.photoId.orEmpty(),
					size = if (compact) 48.dp else 140.dp,
				)

				if (!compact && name.isNotBlank()) {
					Text(
						text = name,
						style = MeridianType.bodyName,
						color = palette.textPrimary,
						maxLines = 2,
					)
				}
			}
		}
	}
}