package com.nmichail.meridian.features.notifications.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.notifications.R
import com.nmichail.meridian.features.notifications.presentation.NotificationsStore
import com.nmichail.meridian.shared.push.domain.entity.NotificationEvent
import com.nmichail.meridian.shared.push.domain.entity.NotificationKind

@Composable
internal fun NotificationRow(
	event: NotificationEvent,
	onIntent: (NotificationsStore.Intent) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable {
				onIntent(NotificationsStore.Intent.Open(event = event))
			}
			.padding(horizontal = 16.dp, vertical = 12.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		NoticeAvatar(
			event = event,
		)

		Column(modifier = Modifier.weight(1f)) {
			Text(
				text = event.title,
				style = MeridianType.bodyDefault,
				color = palette.textPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)

			Text(
				text = notificationBody(
					event = event,
				),
				style = MeridianType.captionSmall,
				color = palette.textSecondary,
				maxLines = 2,
				overflow = TextOverflow.Ellipsis,
			)
		}

		Column(horizontalAlignment = Alignment.End) {
			Text(
				text = formatNotificationTime(event.createdAt),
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
private fun notificationBody(
	event: NotificationEvent,
): String = when (event.kind) {
	NotificationKind.MESSAGE -> {
		val label = stringResource(R.string.notifications_voice)
		val preview = event.body
			.substringAfter(": ")
			.takeIf { value -> event.body != value }
			?: event.body

		if (!preview.startsWith("voice-") || !preview.endsWith(".m4a")) {
			event.body
		} else {
			val author = event.body
				.substringBefore(": ")
				.takeIf { value ->
					value != event.body && value.isNotBlank()
				}

			if (author == null) {
				label
			} else {
				"$author: $label"
			}
		}
	}

	NotificationKind.CALL    -> stringResource(R.string.notifications_incoming_call)
	NotificationKind.MISSED  -> stringResource(R.string.notifications_missed_call)
}