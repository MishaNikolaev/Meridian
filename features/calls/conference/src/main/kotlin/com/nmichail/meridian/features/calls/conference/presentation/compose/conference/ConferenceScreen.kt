package com.nmichail.meridian.features.calls.conference.presentation.compose.conference

import android.Manifest
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
import com.nmichail.meridian.component.ui.theme.MeridianSystemBars
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.SelectedTheme
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.calls.conference.R
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceMedia
import com.nmichail.meridian.features.calls.conference.domain.entity.ConferenceParticipant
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

	val keyboard = LocalSoftwareKeyboardController.current
	LaunchedEffect(Unit) {
		keyboard?.hide()
	}

	val video = (state as? ConferenceState.Content)?.media?.let { media ->
		media.localVideo != null || media.participants.any { participant -> participant.video != null }
	} == true
	MeridianSystemBars(
		color = Color.Transparent,
		lightIcons = !video && !SelectedTheme.isDarkTheme(),
	)

	ConferenceStage(state = state, onIntent = onIntent)
}

@Composable
private fun ConferenceStage(
	state: ConferenceState,
	onIntent: (ConferenceIntent) -> Unit,
) {
	val openedAt = rememberSaveable { SystemClock.elapsedRealtime() }
	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		when (state) {
			ConferenceState.Initial -> ConferenceRoom(
				title = "",
				code = "",
				profile = null,
				participantProfiles = emptyMap(),
				media = openingMedia(connectedAt = openedAt),
				recording = false,
				onIntent = onIntent,
			)

			is ConferenceState.Loading -> if (!state.minimized) {
				ConferenceRoom(
					title = state.title,
					code = state.code,
					profile = state.profile,
					participantProfiles = state.participantProfiles,
					media = openingMedia(title = state.title, photo = state.photoId, connectedAt = openedAt),
					recording = false,
					onIntent = onIntent,
				)
			}

			is ConferenceState.Error -> ConferenceFault(
				message = state.message,
				onBack = { onIntent(ConferenceIntent.End) },
				modifier = Modifier.align(Alignment.Center),
			)

			is ConferenceState.Content -> if (!state.minimized) {
				ConferenceRoom(
					title = state.title,
					code = state.code,
					profile = state.profile,
					participantProfiles = state.participantProfiles,
					media = state.media,
					recording = state.recording,
					onIntent = onIntent,
				)
			}
		}
	}
}

@Composable
private fun ConferenceFault(
	message: Int,
	onBack: () -> Unit,
	modifier: Modifier,
) {
	Column(
		modifier = modifier.padding(horizontal = 32.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Text(
			text = stringResource(message),
			style = MeridianType.bodyDefault,
			color = palette.textSecondary,
			textAlign = TextAlign.Center,
		)
		Text(
			text = stringResource(R.string.calls_conference_back),
			style = MeridianType.bodyDefault,
			color = palette.textPrimary,
			modifier = Modifier
				.padding(top = 20.dp)
				.clickable(onClick = onBack)
				.padding(horizontal = 16.dp, vertical = 8.dp),
		)
	}
}

@Composable
private fun ConferenceRoom(
	title: String,
	code: String,
	profile: PersonPhoto?,
	participantProfiles: Map<String, PersonPhoto?>,
	media: ConferenceMedia,
	recording: Boolean,
	onIntent: (ConferenceIntent) -> Unit,
) {
	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		ConferencePictures(
			code = code,
			profile = profile,
			participantProfiles = participantProfiles,
			media = media,
		)

		ConferenceHeader(
			title = title,
			media = media,
			recording = recording,
			modifier = Modifier
				.align(Alignment.TopStart)
				.statusBarsPadding()
				.padding(end = 72.dp),
		)

		MinimizeConferenceButton(
			modifier = Modifier
				.align(Alignment.TopEnd)
				.statusBarsPadding(),
			onClick = { onIntent(ConferenceIntent.Minimize) },
		)

		CallControls(
			modifier = Modifier.align(Alignment.BottomCenter),
			muted = media.microphone != true,
			camera = media.camera,
			onMute = {
				onIntent(ConferenceIntent.ToggleMicrophone)
			},
			onCamera = {
				onIntent(ConferenceIntent.ToggleCamera)
			},
			onSpeaker = {
				onIntent(ConferenceIntent.ToggleSpeaker)
			},
			onMore = {
				onIntent(ConferenceIntent.ToggleRecord)
			},
			recording = recording,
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
private fun ConferencePictures(
	code: String,
	profile: PersonPhoto?,
	participantProfiles: Map<String, PersonPhoto?>,
	media: ConferenceMedia,
) {
	val participants = media.participants
	var focused by rememberSaveable(code) { mutableStateOf<String?>(null) }
	val remote = participants.firstOrNull { participant -> participant.userId == focused }
	val localMain = remote == null
	Box(modifier = Modifier.fillMaxSize()) {
		ConferencePicture(
			video = if (localMain) media.localVideo else remote.video,
			profile = if (localMain) {
				profile
			} else {
				participantProfiles[remote.userId]
			},
			modifier = Modifier.fillMaxSize(),
			compact = false,
			speaking = if (localMain) media.speaking else remote.speaking,
		)

		if (participants.isNotEmpty()) {
			LazyRow(
				modifier = Modifier
					.align(Alignment.BottomEnd)
					.navigationBarsPadding()
					.padding(start = 12.dp, end = 12.dp, bottom = 96.dp),
				horizontalArrangement = Arrangement.spacedBy(8.dp),
			) {
				if (!localMain) {
					item {
						ConferencePicture(
							video = media.localVideo,
							profile = profile,
							modifier = Modifier.size(width = 104.dp, height = 132.dp),
							compact = true,
							speaking = media.speaking,
							onClick = { focused = null },
						)
					}
				}

				items(
					participants.filter { participant -> participant.userId != focused },
					key = { it.userId },
				) { participant ->
					ConferenceThumb(
						participant = participant,
						profile = participantProfiles[participant.userId],
						onClick = { focused = participant.userId },
					)
				}
			}
		}
	}
}

@Composable
private fun ConferenceThumb(
	participant: ConferenceParticipant,
	profile: PersonPhoto?,
	onClick: () -> Unit,
) {
	ConferencePicture(
		video = participant.video,
		profile = profile,
		modifier = Modifier.size(width = 104.dp, height = 132.dp),
		compact = true,
		speaking = participant.speaking,
		onClick = onClick,
	)
}

@Composable
private fun ConferenceHeader(
	title: String,
	media: ConferenceMedia,
	recording: Boolean,
	modifier: Modifier,
) {
	Column(
		modifier = modifier
			.padding(16.dp)
			.clip(RoundedCornerShape(12.dp))
			.background(palette.captionScrim)
			.padding(horizontal = 12.dp, vertical = 8.dp),
	) {
		Text(
			text = title.ifBlank { stringResource(R.string.calls_live_title) },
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

		if (recording) {
			Text(
				text = stringResource(R.string.calls_recording),
				style = MeridianType.captionSmall,
				color = Color.White,
			)
		}
	}
}

private fun openingMedia(
	connectedAt: Long,
	title: String = "",
	photo: String = "",
): ConferenceMedia = ConferenceMedia(
	connectedAt = connectedAt,
	localVideo = null,
	microphone = true,
	camera = true,
	speaking = false,
	participants = emptyList(),
	title = title,
	photo = photo,
)

@Composable
internal fun ConferencePicture(
	video: ConferenceVideo?,
	profile: PersonPhoto?,
	modifier: Modifier,
	compact: Boolean,
	speaking: Boolean = false,
	onClick: (() -> Unit)? = null,
) {
	val shape = RoundedCornerShape(if (compact) 16.dp else 0.dp)
	val frame = modifier
		.clip(shape)
		.background(
			when {
				compact       -> palette.surface
				video != null -> Color.Black
				else          -> palette.page
			},
		)
		.then(
			if (speaking) {
				Modifier.border(3.dp, palette.callSpeaking, shape)
			} else {
				Modifier
			},
		)
		.then(
			if (onClick == null) {
				Modifier
			} else {
				Modifier.clickable(onClick = onClick)
			},
		)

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