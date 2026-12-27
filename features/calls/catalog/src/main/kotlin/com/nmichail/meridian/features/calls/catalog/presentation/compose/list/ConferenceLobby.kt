package com.nmichail.meridian.features.calls.catalog.presentation.compose.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.core.network.config.withConferenceTitle
import com.nmichail.meridian.features.calls.catalog.R

@Composable
internal fun ConferenceLobby(
	title: String,
	link: String,
	host: Boolean,
	opened: Boolean,
	onStart: () -> Unit,
	onLeave: () -> Unit,
) {
	val name = title.ifBlank { stringResource(R.string.calls_live_title) }
	val heading = if (host) R.string.calls_lobby_wait else R.string.calls_lobby_invited
	val waiting = !host && !opened
	val body = stringResource(
		when {
			host    -> R.string.calls_lobby_body
			waiting -> R.string.calls_lobby_wait_guest
			else    -> R.string.calls_lobby_guest
		},
		name,
	)
	val action = if (host) R.string.calls_start else R.string.calls_enter

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page)
			.navigationBarsPadding(),
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Spacer(modifier = Modifier.weight(1f))
		LobbyClock()
		Text(
			text = stringResource(heading),
			style = MeridianType.titleScreen,
			color = palette.textPrimary,
			textAlign = TextAlign.Center,
			modifier = Modifier.padding(top = 28.dp, start = 32.dp, end = 32.dp),
		)

		Text(
			text = body,
			style = MeridianType.bodyDefault,
			color = palette.textSecondary,
			textAlign = TextAlign.Center,
			modifier = Modifier.padding(top = 8.dp, start = 40.dp, end = 40.dp),
		)

		Spacer(modifier = Modifier.weight(1f))
		LobbyControls(link.withConferenceTitle(title))
		if (!waiting) {
			FormButton(
				label = stringResource(action),
				onClick = onStart,
				inset = false,
			)
		}

		Text(
			text = stringResource(R.string.calls_leave),
			style = MeridianType.titleCard,
			color = palette.textPrimary,
			modifier = Modifier
				.padding(top = 36.dp, bottom = 20.dp)
				.clickable(onClick = onLeave)
				.padding(horizontal = 16.dp, vertical = 8.dp),
		)
	}
}

@Composable
private fun LobbyControls(shared: String) {
	var microphone by rememberSaveable { mutableStateOf(false) }
	var camera by rememberSaveable { mutableStateOf(false) }
	val context = LocalContext.current

	Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
		LobbySwitch(
			icon = if (microphone) R.drawable.ic_call_mic else R.drawable.ic_call_mic_off,
			label = stringResource(if (microphone) R.string.calls_lobby_mic else R.string.calls_lobby_mic_off),
			onClick = { microphone = !microphone },
		)
		LobbySwitch(
			icon = if (camera) R.drawable.ic_call_video else R.drawable.ic_call_video_off,
			label = stringResource(if (camera) R.string.calls_lobby_video else R.string.calls_lobby_video_off),
			onClick = { camera = !camera },
		)
		if (shared.isNotEmpty()) {
			LobbySwitch(
				icon = R.drawable.ic_call_share,
				label = stringResource(R.string.calls_share),
				onClick = { context.shareConferenceLink(shared) },
			)
		}
	}
}

@Composable
private fun LobbyClock() {
	Box(
		modifier = Modifier
			.size(104.dp)
			.clip(CircleShape)
			.background(palette.borderDefault),
		contentAlignment = Alignment.Center,
	) {
		Image(
			painter = painterResource(R.drawable.ic_call_clock),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier.size(36.dp),
		)
	}
}

@Composable
private fun LobbySwitch(icon: Int, label: String, onClick: () -> Unit) {
	Column(
		modifier = Modifier
			.width(88.dp)
			.clickable(onClick = onClick),
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Box(
			modifier = Modifier
				.size(72.dp)
				.clip(CircleShape)
				.background(palette.borderDefault),
			contentAlignment = Alignment.Center,
		) {
			Image(
				painter = painterResource(icon),
				contentDescription = null,
				colorFilter = ColorFilter.tint(palette.textPrimary),
				modifier = Modifier.size(26.dp),
			)
		}

		Text(
			text = label,
			style = MeridianType.captionDefault,
			color = palette.textSecondary,
			textAlign = TextAlign.Center,
			modifier = Modifier.padding(top = 8.dp),
		)
	}
}