package com.nmichail.meridian.features.notifications.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.error.MUiErrorInPlace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.notifications.R
import com.nmichail.meridian.features.notifications.presentation.NotificationsIntent
import com.nmichail.meridian.features.notifications.presentation.NotificationsState
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.entity.NotificationKind
import com.nmichail.meridian.component.ui.R as UiR
import kotlinx.coroutines.flow.StateFlow

@Composable
fun NotificationsScreen(
	state: StateFlow<NotificationsState>,
	onIntent: (NotificationsIntent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()
	LaunchedEffect(Unit) {
		onIntent(NotificationsIntent.Load)
	}

	val current = uiState

	if (current is NotificationsState.Content && current.items.isNotEmpty()) {
		LazyColumn(
			modifier = Modifier
				.fillMaxSize()
				.background(palette.page),
			contentPadding = PaddingValues(bottom = 24.dp),
		) {
			item(key = "title") {
				NotificationsTitle()
			}
			items(current.items, key = { item -> item.event.id }) { item ->
				NotificationRow(
					event = item.event,
					timeLabel = item.timeLabel,
					onClick = { onIntent(NotificationsIntent.Open(item.event)) },
				)
			}
		}

		return
	}

	NotificationsStatus(
		current = current,
		onRetry = { onIntent(NotificationsIntent.Load) },
	)
}

@Composable
private fun NotificationsStatus(
	current: NotificationsState,
	onRetry: () -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		NotificationsTitle()

		when (current) {
			NotificationsState.Initial,
			NotificationsState.Loading,
			-> Box(
				modifier = Modifier.fillMaxSize(),
				contentAlignment = Alignment.Center,
			) {
				CircularProgressIndicator(color = palette.accentPrimary)
			}

			is NotificationsState.Error -> Box(
				modifier = Modifier
					.fillMaxSize()
					.padding(horizontal = 24.dp),
				contentAlignment = Alignment.Center,
			) {
				MUiErrorInPlace(
					message = stringResource(current.message),
					retry = stringResource(UiR.string.error_retry),
					onRetry = onRetry,
				)
			}

			is NotificationsState.Content -> NotificationsEmpty()
		}
	}
}

@Composable
private fun NotificationsTitle() {
	Text(
		text = stringResource(R.string.notifications_title),
		style = MeridianType.titleCard,
		color = palette.textPrimary,
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 16.dp, vertical = 16.dp),
	)
}

@Composable
private fun NotificationsEmpty() {
	Box(
		modifier = Modifier
			.fillMaxSize()
			.padding(horizontal = 40.dp),
		contentAlignment = Alignment.Center,
	) {
		Text(
			text = stringResource(R.string.notifications_empty),
			style = MeridianType.bodyDefault,
			color = palette.textSecondary,
		)
	}
}

@Composable
private fun NotificationRow(
	event: NotificationEvent,
	timeLabel: String,
	onClick: () -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = onClick)
			.padding(horizontal = 16.dp, vertical = 12.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		NoticeAvatar(event)

		Column(modifier = Modifier.weight(1f)) {
			Text(
				text = event.title,
				style = MeridianType.bodyDefault,
				color = palette.textPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)

			Text(
				text = notificationBody(event),
				style = MeridianType.captionSmall,
				color = palette.textSecondary,
				maxLines = 2,
				overflow = TextOverflow.Ellipsis,
			)
		}

		Column(horizontalAlignment = Alignment.End) {
			Text(
				text = timeLabel,
				style = MeridianType.captionSmall,
				color = palette.textSecondary,
			)

			if (!event.read) {
				Box(
					modifier = Modifier
						.padding(top = 6.dp)
						.size(8.dp)
						.clip(CircleShape)
						.background(palette.accentPrimary),
				)
			}
		}
	}
}

@Composable
private fun notificationBody(event: NotificationEvent): String = when (event.kind) {
	NotificationKind.MESSAGE -> {
		val label = stringResource(R.string.notifications_voice)
		val preview = event.body.substringAfter(": ").takeIf { event.body != it } ?: event.body
		if (!preview.startsWith("voice-") || !preview.endsWith(".m4a")) {
			event.body
		} else {
			val author = event.body.substringBefore(": ").takeIf { value -> value != event.body && value.isNotBlank() }
			if (author == null) label else "$author: $label"
		}
	}
	NotificationKind.CALL -> stringResource(R.string.notifications_incoming_call)
	NotificationKind.MISSED -> stringResource(R.string.notifications_missed_call)
}

@Composable
private fun NoticeAvatar(event: NotificationEvent) {
	if (event.chatId == BOT_CHAT || event.photoId == BOT_CHAT) {
		BotNoticeAvatar()
	} else if (event.chatId == JIRA_CHAT || event.photoId == JIRA_CHAT) {
		AtlassianNoticeAvatar()
	} else if (event.chatId == VACATION_CHAT || event.photoId == VACATION_CHAT) {
		NoticePhotoAvatar(UiR.drawable.vacation_bot_avatar)
	} else if (event.chatId == CONFERENCE_CHAT || event.photoId == CONFERENCE_CHAT) {
		NoticePhotoAvatar(UiR.drawable.conference_bot_avatar)
	} else if (event.chatId == RECORDINGS_CHAT || event.photoId == RECORDINGS_CHAT) {
		BotNoticeAvatar(initials = "RB", ink = palette.statusError)
	} else {
		PhotoFace(
			name = event.chatTitle.ifBlank { event.title },
			photoId = event.photoId,
			size = 48.dp,
		)
	}
}

@Composable
private fun BotNoticeAvatar(initials: String = "CR", ink: Color = Color.Black) {
	Box(
		modifier = Modifier
			.size(48.dp)
			.clip(CircleShape)
			.background(Color.White)
			.border(1.dp, palette.borderDefault, CircleShape),
		contentAlignment = Alignment.Center,
	) {
		Text(
			text = initials,
			style = MeridianType.bodyName.copy(fontWeight = FontWeight.Bold),
			color = ink,
		)
	}
}

@Composable
private fun AtlassianNoticeAvatar() {
	Box(
		modifier = Modifier
			.size(48.dp)
			.clip(CircleShape)
			.background(Color.White)
			.border(1.dp, palette.borderDefault, CircleShape),
		contentAlignment = Alignment.Center,
	) {
		Image(
			painter = painterResource(UiR.drawable.atlassian_mark),
			contentDescription = "Atlassian",
			modifier = Modifier
				.size(48.dp)
				.padding(8.dp),
		)
	}
}

@Composable
private fun NoticePhotoAvatar(drawable: Int) {
	Image(
		painter = painterResource(drawable),
		contentDescription = null,
		modifier = Modifier.size(48.dp).clip(CircleShape),
		contentScale = ContentScale.Crop,
	)
}

private const val BOT_CHAT = "bot:review"
private const val JIRA_CHAT = "bot:jira"
private const val VACATION_CHAT = "bot:vacation"
private const val CONFERENCE_CHAT = "bot:conference"
private const val RECORDINGS_CHAT = "bot:recordings"
