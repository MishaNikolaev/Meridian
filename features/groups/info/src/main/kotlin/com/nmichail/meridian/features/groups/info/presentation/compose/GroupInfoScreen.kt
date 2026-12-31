package com.nmichail.meridian.features.groups.info.presentation.compose

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.error.MUiErrorInPlace
import com.nmichail.meridian.component.ui.snackbar.MUiSnackbarHost
import com.nmichail.meridian.component.ui.snackbar.showErrorSnackBar
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.text.MUiLinkedText
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.SelectedTheme
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.groups.info.R
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoStore
import com.nmichail.meridian.features.groups.info.presentation.compose.component.AddMembers
import com.nmichail.meridian.features.groups.info.presentation.compose.component.DetailCard
import com.nmichail.meridian.features.groups.info.presentation.compose.component.GroupActions
import com.nmichail.meridian.features.groups.info.presentation.compose.component.GroupGallery
import com.nmichail.meridian.features.groups.info.presentation.compose.component.GroupMedia
import com.nmichail.meridian.features.groups.info.presentation.compose.component.GroupNotificationsDialog
import com.nmichail.meridian.features.groups.info.presentation.compose.component.GroupSearch
import com.nmichail.meridian.features.groups.info.presentation.compose.component.MemberCard

@Composable
internal fun GroupInfoScreen(
	state: StateFlow<GroupInfoStore.State>,
	onIntent: (GroupInfoStore.Intent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()

	when (val current = uiState) {
		GroupInfoStore.State.Initial -> return

		is GroupInfoStore.State.Loading -> GroupInfoLoading()

		is GroupInfoStore.State.Content -> GroupInfoLoaded(
			state = current,
			onIntent = onIntent,
		)

		is GroupInfoStore.State.Error -> GroupInfoError(
			state = current,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun GroupInfoLoading() {
	Box(
		modifier = Modifier.fillMaxSize(),
		contentAlignment = Alignment.Center,
	) {
		CircularProgressIndicator(color = palette.accentPrimary)
	}
}

@Composable
private fun GroupInfoError(
	state: GroupInfoStore.State.Error,
	onIntent: (GroupInfoStore.Intent) -> Unit,
) {
	Box(modifier = Modifier.fillMaxSize()) {
		MUiErrorInPlace(
			message = stringResource(state.message),
			retry = stringResource(UiR.string.error_retry),
			back = stringResource(UiR.string.error_back),
			onRetry = {
				onIntent(
					GroupInfoStore.Intent.Load(
						chatId = state.content.chatId,
						title = state.content.title,
						members = state.content.mates.filter { mate ->
							!mate.self
						}.map { mate -> mate.name },
						corporate = state.content.corporate,
					),
				)
			},
			onBack = {
				onIntent(GroupInfoStore.Intent.Back)
			},
			modifier = Modifier.align(Alignment.Center),
		)
	}
}

@Composable
private fun GroupInfoLoaded(
	state: GroupInfoStore.State.Content,
	onIntent: (GroupInfoStore.Intent) -> Unit,
) {
	Box(modifier = Modifier.fillMaxSize()) {
		GroupInfoPage(
			state = state,
			onIntent = onIntent,
		)

		GroupAlerts(state = state)

		GroupNotificationsDialog(
			state = state,
			onIntent = onIntent,
		)

		val openedMediaId = state.openedMediaId
		if (openedMediaId != null) {
			GroupGallery(
				files = state.files,
				photoId = openedMediaId,
				onClose = {
					onIntent(GroupInfoStore.Intent.Back)
				},
				onPlay = { file ->
					onIntent(GroupInfoStore.Intent.PlaySaved(file))
				},
			)
		}
	}
}

@Composable
private fun GroupInfoPage(
	state: GroupInfoStore.State.Content,
	onIntent: (GroupInfoStore.Intent) -> Unit,
) {
	if (state.searchQuery != null) {
		GroupSearch(
			state = state,
			onIntent = onIntent,
		)
	} else if (state.adding) {
		AddMembers(
			state = state,
			onIntent = onIntent,
		)
	} else if (state.media) {
		GroupMedia(
			state = state,
			onIntent = onIntent
		)
	} else if (state.channel) {
		ChannelCard(
			state = state,
			onIntent = onIntent,
		)
	} else {
		GroupInfoBody(
			state = state,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun GroupInfoBar(
	state: GroupInfoStore.State.Content,
	onIntent: (GroupInfoStore.Intent) -> Unit,
) {
	val border = palette.borderDefault

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.bar)
			.drawBehind {
				val width = 1.dp.toPx()

				drawLine(
					border,
					Offset(0f, size.height),
					Offset(size.width, size.height),
					width,
				)
			}
			.padding(horizontal = 16.dp, vertical = 14.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(4.dp),
	) {
		Image(
			painter = painterResource(UiR.drawable.ic_back),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier
				.size(16.dp)
				.clickable {
					onIntent(GroupInfoStore.Intent.Back)
				},
		)

		Box(modifier = Modifier.weight(1f))

		if (state.canEdit) {
			Image(
				painter = painterResource(R.drawable.ic_group_edit),
				contentDescription = null,
				colorFilter = ColorFilter.tint(palette.textPrimary),
				modifier = Modifier
					.size(16.dp)
					.clickable {
						onIntent(GroupInfoStore.Intent.Edit)
					},
			)
		}
	}
}

@Composable
private fun GroupInfoBody(
	state: GroupInfoStore.State.Content,
	onIntent: (GroupInfoStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		GroupInfoBar(
			state = state,
			onIntent = onIntent,
		)

		Column(
			modifier = Modifier
				.weight(1f)
				.fillMaxWidth()
				.verticalScroll(rememberScrollState())
				.padding(
					start = 16.dp, top = 20.dp,
					end = 16.dp, bottom = 16.dp
				),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			GroupHead(state = state)

			if (state.description.isNotEmpty()) {
				DescriptionCard(description = state.description)
			}

			GroupActions(
				state = state,
				onIntent = onIntent,
			)

			DetailCard(
				state = state,
				onIntent = onIntent,
			)

			MemberCard(
				state = state,
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun GroupHead(
	state: GroupInfoStore.State.Content,
) {
	Column(
		modifier = Modifier.fillMaxWidth(),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(6.dp),
	) {
		PhotoFace(
			name = state.title,
			photoId = state.photo,
			size = 88.dp,
			corner = 14.dp,
			style = MeridianType.titleCard,
		)

		Text(
			text = state.title,
			style = MeridianType.titleCard,
			color = palette.textPrimary,
			textAlign = TextAlign.Center,
		)
	}
}

@Composable
private fun BoxScope.GroupAlerts(
	state: GroupInfoStore.State.Content,
) {
	val scope = rememberCoroutineScope()

	val snackBarHostState = remember { SnackbarHostState() }
	val leaveMessage = stringResource(R.string.group_leave_owner)
	val transferMessage = stringResource(R.string.group_transfer_failed)
	val removeMessage = stringResource(R.string.group_remove_owner)

	LaunchedEffect(state.refused) {
		if (state.refused) {
			scope.showErrorSnackBar(
				snackBarHostState = snackBarHostState,
				message = leaveMessage
			)
		}
	}

	LaunchedEffect(state.failed) {
		if (state.failed) {
			scope.showErrorSnackBar(
				snackBarHostState = snackBarHostState,
				message = transferMessage
			)
		}
	}

	LaunchedEffect(state.denied) {
		if (state.denied > 0) {
			scope.showErrorSnackBar(
				snackBarHostState = snackBarHostState,
				message = removeMessage
			)
		}
	}

	MUiSnackbarHost(
		snackBarHostState = snackBarHostState,
		modifier = Modifier
			.align(Alignment.BottomCenter)
			.padding(horizontal = 16.dp, vertical = 24.dp),
	)
}

@Composable
private fun DescriptionCard(description: String) {
	val context = LocalContext.current
	MUiLinkedText(
		text = description,
		style = MeridianType.bodySmall,
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(20.dp))
			.background(palette.surface)
			.padding(
				horizontal = 16.dp,
				vertical = 14.dp
			),
		linkText = null,
		textColor = palette.textPrimary,
		linkColor = if (SelectedTheme.isDarkTheme()) Color.White else palette.accentPrimary,
		maxLines = Int.MAX_VALUE,
		overflow = TextOverflow.Clip,
		onTextLayout = null,
		mentionColor = null,
		onLinkClick = { url ->
			try {
				context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
			} catch (_: ActivityNotFoundException) {
			}
		},
		onLinkLongClick = {},
		onMentionClick = {},
		selfId = "",
	)
}
