package com.nmichail.meridian.features.calls.personal.presentation.compose.call

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.features.calls.catalog.R
import com.nmichail.meridian.features.calls.catalog.presentation.compose.media.RequestCallPermissions
import com.nmichail.meridian.features.calls.personal.presentation.PersonalCallIntent
import com.nmichail.meridian.features.calls.personal.presentation.PersonalCallState
import com.nmichail.meridian.features.calls.ring.playCallEnd
import com.nmichail.meridian.shared.calls.domain.entity.CallPhase
import com.nmichail.meridian.shared.calls.domain.entity.RingStage
import kotlinx.coroutines.flow.StateFlow

@Composable
fun PersonalCallContent(
	state: StateFlow<PersonalCallState>,
	open: PersonalCallIntent.Open,
	title: String,
	personId: String,
	onIntent: (PersonalCallIntent) -> Unit,
	onClose: () -> Unit,
) {
	val current by state.collectAsStateWithLifecycle()
	LaunchedEffect(Unit) {
		onIntent(open)
	}
	val context = LocalContext.current
	when (val call = current) {
		is PersonalCallState.Initial -> {}
		is PersonalCallState.Loading -> CallLoading()
		is PersonalCallState.Error -> CallError(call.message)
		is PersonalCallState.Content -> {
			LaunchedEffect(call.stage, call.callId) {
				if (call.callId.isBlank() || call.stage != RingStage.ENDED) {
					return@LaunchedEffect
				}
				playCallEnd(context)
			}
			if (call.stage == RingStage.ENDED) {
				LaunchedEffect(Unit) { onClose() }
			} else {
				OpenedCall(
					state = call,
					title = title,
					personId = personId,
					onIntent = onIntent,
				)
			}
		}
	}
}

@Composable
private fun OpenedCall(
	state: PersonalCallState.Content,
	title: String,
	personId: String,
	onIntent: (PersonalCallIntent) -> Unit,
) {
	LaunchedEffect(state.callId, state.stage, state.connection) {
		if (state.connection == null || state.callId.isBlank()) {
			return@LaunchedEffect
		}
		if (state.stage == RingStage.INCOMING || state.stage == RingStage.ENDED) {
			return@LaunchedEffect
		}
		onIntent(PersonalCallIntent.Invite)
	}

	CallMedia(
		state = state,
		title = title,
		personId = personId,
		onIntent = onIntent,
		onStage = { phase -> onIntent(PersonalCallIntent.Phase(phase)) },
	)
}

@Composable
private fun CallLoading() {
	Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		CircularProgressIndicator()
	}
}

@Composable
private fun CallError(message: Int) {
	Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		Text(text = stringResource(message))
	}
}

@Composable
private fun CallMedia(
	state: PersonalCallState.Content,
	title: String,
	personId: String,
	onIntent: (PersonalCallIntent) -> Unit,
	onStage: (CallPhase) -> Unit,
) {
	LaunchedEffect(personId) {
		onIntent(PersonalCallIntent.LoadFace(personId))
	}

	LaunchedEffect(state.stage) {
		onIntent(
			if (state.stage == RingStage.OUTGOING) {
				PersonalCallIntent.PlayOutgoing
			} else {
				PersonalCallIntent.StopOutgoing
			},
		)
	}

	RequestCallPermissions(
		video = state.video,
		active = state.connection == null && state.stage == RingStage.LIVE,
		onGranted = { onIntent(PersonalCallIntent.LoadIce) },
	)

	RingCall(
		name = title.ifBlank { stringResource(R.string.calls_incoming) },
		userId = personId,
		stage = state.stage,
		video = state.video,
		connected = state.connection != null,
		remoteVideo = state.remoteVideo,
		muted = state.muted,
		connectedAt = state.connectedAt,
		onStage = onStage,
		onIntent = onIntent,
	)
}