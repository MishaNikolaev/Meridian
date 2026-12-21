package com.nmichail.meridian.features.chat.presentation.compose.component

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.compose.Screen
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.component.ui.theme.select
import com.nmichail.meridian.features.bots.presentation.compose.BotAvatar
import com.nmichail.meridian.features.chat.R

internal val BOTS = listOf(
	ListedBot("review", R.string.bot_review_title, R.string.catalog_review_preview, R.string.bot_review_initials, null, 0),
	ListedBot("notifications", R.string.bot_notifications_title, R.string.bot_notifications_preview, R.string.bot_notifications_initials, R.string.bot_notifications_time, unread = 5),
	ListedBot("recordings", R.string.bot_recordings_title, R.string.bot_recordings_preview, R.string.bot_recordings_initials, R.string.bot_recordings_time, 0),
	ListedBot("conference", R.string.bot_conference_title, R.string.bot_conference_preview, R.string.bot_conference_initials, R.string.bot_conference_time, 0),
	ListedBot("vacation", R.string.bot_vacation_title, R.string.bot_vacation_preview, R.string.bot_vacation_initials, R.string.bot_vacation_time, 0),
	ListedBot("poll", R.string.bot_poll_title, R.string.bot_poll_preview, R.string.bot_poll_initials, null, 0),
	ListedBot("webhook", R.string.bot_webhook_title, R.string.bot_webhook_preview, R.string.bot_webhook_initials, null, 0),
	ListedBot("standup", R.string.bot_standup_title, R.string.bot_standup_preview, R.string.bot_standup_initials, null, 0),
)

@Composable
fun BotList(
	onOpen: (String, String) -> Unit,
	modifier: Modifier = Modifier,
	reviewPreview: String,
	reviewSentAt: String,
	reviewUnread: Int,
) {
	LazyColumn(modifier = modifier.fillMaxSize()) {
		items(
			items = BOTS,
			key = { bot -> bot.id },
		) { bot ->
			val live = bot.id == "review"
			BotRow(
				bot = bot,
				onOpen = onOpen,
				preview = if (live && reviewPreview.isNotBlank()) {
					reviewPreview
				} else {
					stringResource(bot.preview)
				},
				time = if (live) {
					formatChatTime(reviewSentAt).takeIf { it.isNotBlank() }
				} else {
					bot.time?.let { stringResource(it) }
				},
				unread = if (live) reviewUnread else bot.unread,
			)
		}
	}
}

@Composable
private fun BotRow(
	bot: ListedBot,
	onOpen: (String, String) -> Unit,
	preview: String,
	time: String?,
	unread: Int,
) {
	val title = stringResource(bot.title)

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable { onOpen(bot.id, title) }
			.padding(horizontal = 16.dp, vertical = 8.dp),
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		BotMark(bot = bot)

		Column(
			modifier = Modifier.weight(1f),
			verticalArrangement = Arrangement.spacedBy(3.dp),
		) {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(6.dp),
			) {
				Image(
					painter = painterResource(R.drawable.ic_type_bot),
					contentDescription = null,
					modifier = Modifier.size(16.dp),
				)

				Text(
					text = title,
					style = MeridianType.bodyDefault,
					color = palette.textPrimary,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
					modifier = Modifier.weight(1f),
				)

				if (time != null) {
					BotTime(
						time = time,
						unread = unread,
					)
				}
			}

			BotPreview(
				preview = preview,
				unread = unread,
			)
		}
	}
}

@Composable
private fun BotMark(bot: ListedBot) {
	if (bot.id == "review") {
		BotAvatar(size = 48)
		return
	}

	val color = when (bot.id) {
		"recordings" -> palette.accentPrimary
		"notifications", "poll" -> palette.accentExternal
		"conference" -> palette.statusError
		"vacation" -> palette.statusSuccess
		"webhook" -> palette.statusWarning
		else -> palette.accentButton
	}

	Box(
		modifier = Modifier
			.size(48.dp)
			.clip(CircleShape)
			.background(color),
		contentAlignment = Alignment.Center,
	) {
		Text(
			text = stringResource(bot.initials),
			style = MeridianType.bodyName,
			color = palette.textOnAccent,
		)
	}
}

@Composable
private fun BotTime(
	time: String,
	unread: Int,
) {
	val color = select(
		active = unread > 0,
		on = palette.accentPrimary,
		off = palette.textSecondary,
	)

	Text(
		text = time,
		style = MeridianType.chatMeta,
		color = color,
	)
}

@Composable
private fun BotPreview(
	preview: String,
	unread: Int,
) {
	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(8.dp),
	) {
		Text(
			text = preview,
			style = MeridianType.captionDefault,
			color = palette.textSecondary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)

		if (unread > 0) {
			UnreadBadge(count = unread)
		}
	}
}

@Preview
@Composable
private fun PreviewBotList() {
	Screen {
		BotList(
			onOpen = { _, _ -> },
			reviewPreview = "",
			reviewSentAt = "",
			reviewUnread = 0,
		)
	}
}