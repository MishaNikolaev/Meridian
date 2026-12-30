package com.nmichail.meridian.features.person.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.error.MUiErrorInPlace
import com.nmichail.meridian.component.ui.snackbar.MUiSnackbarHost
import com.nmichail.meridian.component.ui.snackbar.showErrorSnackBar
import com.nmichail.meridian.component.ui.status.statusNote
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.component.ui.theme.select
import com.nmichail.meridian.features.person.R
import com.nmichail.meridian.features.person.presentation.PersonStore
import kotlinx.coroutines.flow.StateFlow

@Composable
fun PersonScreen(
	userId: String,
	corporate: Boolean,
	state: StateFlow<PersonStore.State>,
	onIntent: (PersonStore.Intent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()
	val snackBarHostState = remember { SnackbarHostState() }
	val context = LocalContext.current

	PersonLoad(userId = userId, corporate = corporate, onIntent = onIntent)

	LaunchedEffect(uiState.cannotOpenSelf) {
		val message = when (uiState.cannotOpenSelf) {
			PersonStore.CannotOpenSelf.Call  -> R.string.person_call_self
			PersonStore.CannotOpenSelf.Write -> R.string.person_write_self
			null                             -> return@LaunchedEffect
		}
		showErrorSnackBar(
			snackBarHostState = snackBarHostState,
			message = context.getString(message),
		)
		onIntent(PersonStore.Intent.DismissCannotOpenSelf)
	}

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page)
			.testTag(PersonTags.ROOT),
	) {
		when (val current = uiState) {
			is PersonStore.State.Initial,
			is PersonStore.State.Loading,
										 -> Unit

			is PersonStore.State.Error   -> MUiErrorInPlace(
				message = stringResource(current.message),
				retry = stringResource(UiR.string.error_retry),
				back = stringResource(UiR.string.error_back),
				onRetry = {
					onIntent(
						PersonStore.Intent.Load(
							userId = userId,
							corporate = corporate,
						),
					)
				},
				onBack = {
					onIntent(PersonStore.Intent.Back)
				},
				modifier = Modifier.align(Alignment.Center),
			)

			is PersonStore.State.Content -> PersonContent(
				state = current,
				onIntent = onIntent,
			)
		}
		MUiSnackbarHost(
			snackBarHostState = snackBarHostState,
			modifier = Modifier.align(Alignment.BottomCenter),
		)
	}
}

@Composable
private fun PersonContent(
	state: PersonStore.State.Content,
	onIntent: (PersonStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState()),
	) {
		PersonToolbar(onIntent)

		Column(
			modifier = Modifier.padding(
				start = 16.dp,
				end = 16.dp,
				bottom = 16.dp
			),
		) {
			PersonIdentity(state)

			PersonActions(onIntent)

			val filled = listOf(
				state.department,
				state.office,
				state.manager,
				state.position,
				state.email,
				state.phone,
			).any { value -> value.isNotEmpty() } || (state.corporate && state.server.isNotEmpty())

			if (filled) {
				PersonFacts(state, onIntent)
			}
		}
	}
}

@Composable
private fun PersonToolbar(onIntent: (PersonStore.Intent) -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(
				horizontal = 8.dp,
				vertical = 6.dp
			),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Box(
			modifier = Modifier.size(24.dp),
			contentAlignment = Alignment.Center,
		) {
			Image(
				painter = painterResource(R.drawable.ic_person_back),
				contentDescription = null,
				colorFilter = ColorFilter.tint(palette.textPrimary),
				modifier = Modifier
					.size(16.dp)
					.clickable {
						onIntent(PersonStore.Intent.Back)
					},
			)
		}
	}
}

@Composable
private fun PersonIdentity(state: PersonStore.State.Content) {
	Column(
		modifier = Modifier.fillMaxWidth(),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(4.dp),
	) {
		PersonMark(state)

		Text(
			text = state.name,
			style = MeridianType.titleSection,
			color = palette.textPrimary,
			textAlign = TextAlign.Center,
			modifier = Modifier.testTag(PersonTags.NAME),
		)

		PersonStatusNote(state)

		PersonStatus(state)

		PersonVacationBanner(state)
	}
}

@Composable
private fun PersonMark(state: PersonStore.State.Content) {
	PhotoFace(
		name = state.name,
		photoId = state.photo,
		size = 96.dp,
		style = MeridianType.titleSection.copy(
			fontWeight = FontWeight.SemiBold,
			fontSize = 35.sp,
			lineHeight = 40.sp,
		),
	)
}

@Composable
private fun PersonStatusNote(state: PersonStore.State.Content) {
	val text = statusNote(
		online = state.online,
		lastSeenAt = state.lastSeenAt,
		onlineShown = true,
	)

	if (text.isEmpty()) {
		return
	}

	Text(
		text = text,
		style = MeridianType.captionDefault,
		color = if (state.online) palette.statusOnline else palette.textSecondary,
		textAlign = TextAlign.Center,
	)
}

@Composable
private fun PersonStatus(state: PersonStore.State.Content) {
	if (state.status.isEmpty() && state.corporate) {
		return
	}

	Row(
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		if (state.status.isNotEmpty()) {
			Row(
				modifier = Modifier
					.clip(RoundedCornerShape(14.dp))
					.background(palette.surface)
					.padding(horizontal = 12.dp, vertical = 5.dp),
				verticalAlignment = Alignment.CenterVertically,
			) {
				Text(
					text = state.status,
					style = MeridianType.captionDefault,
					color = palette.textPrimary,
				)
			}
		}

		if (!state.corporate) {
			Text(
				text = stringResource(R.string.person_external),
				style = MeridianType.captionDefault.copy(fontWeight = FontWeight.SemiBold),
				color = palette.accentExternal,
				modifier = Modifier
					.clip(RoundedCornerShape(14.dp))
					.background(palette.accentExternalSoft)
					.padding(horizontal = 10.dp, vertical = 5.dp),
			)
		}
	}
}

@Composable
private fun PersonActions(onIntent: (PersonStore.Intent) -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(top = 12.dp),
		horizontalArrangement = Arrangement.spacedBy(8.dp),
	) {
		PersonButton(
			icon = R.drawable.ic_person_forum,
			label = R.string.person_write,
			filled = true,
			onClick = {
				onIntent(PersonStore.Intent.Write)
			},
			modifier = Modifier.weight(1f),
		)

		PersonButton(
			icon = R.drawable.ic_person_phone,
			label = R.string.person_call,
			filled = false,
			onClick = { onIntent(PersonStore.Intent.Call) },
			modifier = Modifier.weight(1f),
		)

		PersonButton(
			icon = R.drawable.ic_person_video,
			label = R.string.person_video,
			filled = false,
			onClick = { onIntent(PersonStore.Intent.Video) },
			modifier = Modifier.weight(1f),
		)
	}
}

@Composable
private fun PersonButton(
	icon: Int,
	label: Int,
	filled: Boolean,
	onClick: (() -> Unit)?,
	modifier: Modifier = Modifier,
) {
	val tint = select(
		active = filled,
		on = palette.textOnAccent,
		off = palette.textPrimary,
	)

	val ink = select(
		active = filled,
		on = palette.textOnAccent,
		off = palette.textPrimary,
	)

	Column(
		modifier = modifier
			.clip(RoundedCornerShape(16.dp))
			.background(
				select(
					active = filled,
					on = palette.accentButton,
					off = palette.surface,
				),
			)
			.then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))
			.padding(top = 12.dp, bottom = 10.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(4.dp),
	) {
		Image(
			painter = painterResource(icon),
			contentDescription = null,
			colorFilter = ColorFilter.tint(tint),
			modifier = Modifier.size(22.dp),
		)

		Text(
			text = stringResource(label),
			style = MeridianType.captionSmall,
			color = ink,
		)
	}
}

@Composable
private fun PersonVacationBanner(state: PersonStore.State.Content) {
	if (state.vacationUntil.isEmpty()) {
		return
	}

	Text(
		text = stringResource(R.string.person_vacation_title, state.vacationUntil),
		modifier = Modifier
			.fillMaxWidth()
			.padding(top = 8.dp),
		style = MeridianType.bodySmall,
		color = palette.textPrimary,
		textAlign = TextAlign.Center,
	)
}
