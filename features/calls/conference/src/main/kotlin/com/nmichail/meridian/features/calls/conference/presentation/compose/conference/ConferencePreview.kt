package com.nmichail.meridian.features.calls.conference.presentation.compose.conference

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.features.calls.conference.R
import com.nmichail.meridian.features.calls.conference.presentation.ConferenceState
import kotlin.math.roundToInt

private const val VERTICAL = 0.8f

@Composable
fun ConferencePreview(
	state: ConferenceState.Content,
	onOpen: () -> Unit,
) {
	val participant = state.media.participants.firstOrNull()
	val video = if (participant == null) state.media.localVideo else participant.video
	val profile = if (participant == null) {
		state.profile
	} else {
		state.participantProfiles[participant.userId]
	}
	var horizontal by rememberSaveable(state.code) { mutableFloatStateOf(1f) }
	var vertical by rememberSaveable(state.code) { mutableFloatStateOf(VERTICAL) }

	BoxWithConstraints(
		modifier = Modifier
			.fillMaxSize()
			.windowInsetsPadding(WindowInsets.systemBars),
	) {
		val density = LocalDensity.current
		val right = with(density) { (maxWidth - 116.dp).toPx().coerceAtLeast(0f) }
		val bottom = with(density) { (maxHeight - 148.dp).toPx().coerceAtLeast(0f) }
		val place = Modifier
			.offset {
				IntOffset(
					x = (horizontal * right).roundToInt(),
					y = (vertical * bottom).roundToInt(),
				)
			}
			.size(width = 116.dp, height = 148.dp)
			.clip(RoundedCornerShape(16.dp))
			.clickable(
				onClickLabel = stringResource(R.string.calls_conference_restore),
				onClick = onOpen,
			)
			.pointerInput(right, bottom) {
				detectDragGestures { change, delta ->
					change.consume()
					horizontal = (horizontal + delta.x / right.coerceAtLeast(1f)).coerceIn(0f, 1f)
					vertical = (vertical + delta.y / bottom.coerceAtLeast(1f)).coerceIn(0f, 1f)
				}
			}
		ConferencePicture(
			video = video,
			profile = profile,
			modifier = place,
			compact = true,
		)
	}
}