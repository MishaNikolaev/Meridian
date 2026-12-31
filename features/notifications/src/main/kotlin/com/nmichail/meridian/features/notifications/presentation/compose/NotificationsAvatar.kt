package com.nmichail.meridian.features.notifications.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.component.ui.R as UiR

private const val BOT_CHAT = "bot:review"
private const val JIRA_CHAT = "bot:jira"
private const val VACATION_CHAT = "bot:vacation"
private const val CONFERENCE_CHAT = "bot:conference"
private const val RECORDINGS_CHAT = "bot:recordings"

@Composable
internal fun NoticeAvatar(
	event: NotificationEvent,
) {
	when {
		event.matches(BOT_CHAT)        -> BotNoticeAvatar()
		event.matches(JIRA_CHAT)       -> AtlassianNoticeAvatar()
		event.matches(VACATION_CHAT)   -> NoticePhotoAvatar(UiR.drawable.vacation_bot_avatar)
		event.matches(CONFERENCE_CHAT) -> NoticePhotoAvatar(UiR.drawable.conference_bot_avatar)
		event.matches(RECORDINGS_CHAT) -> BotNoticeAvatar(
			initials = "RB",
			ink = palette.statusError,
		)

		else                           -> PhotoFace(
			name = event.chatTitle.ifBlank {
				event.title
			},
			photoId = event.photoId,
			size = 48.dp,
		)
	}
}

private fun NotificationEvent.matches(chat: String): Boolean =
	chatId == chat || photoId == chat

@Composable
private fun BotNoticeAvatar(
	initials: String = "CR",
	ink: Color = Color.Black
) {
	Box(
		modifier = Modifier
			.size(48.dp)
			.clip(CircleShape)
			.background(Color.White)
			.border(
				1.dp,
				palette.borderDefault, CircleShape
			),
		contentAlignment = Alignment.Center,
	) {
		Text(
			text = initials,
			style = MeridianType.bodyName.copy(
				fontWeight = FontWeight.Bold
			),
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
			.border(
				1.dp,
				palette.borderDefault,
				CircleShape
			),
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
		modifier = Modifier
			.size(48.dp)
			.clip(CircleShape),
		contentScale = ContentScale.Crop,
	)
}