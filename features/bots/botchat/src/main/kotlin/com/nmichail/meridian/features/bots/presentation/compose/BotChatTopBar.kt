package com.nmichail.meridian.features.bots.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.bots.R
import com.nmichail.meridian.features.bots.presentation.BotChatIntent
import com.nmichail.meridian.shared.bots.domain.entity.Bot
import com.nmichail.meridian.shared.bots.presentation.compose.AtlassianAvatar
import com.nmichail.meridian.shared.bots.presentation.compose.ConferenceAvatar
import com.nmichail.meridian.shared.bots.presentation.compose.GithubBotAvatar
import com.nmichail.meridian.shared.bots.presentation.compose.RecordingsAvatar
import com.nmichail.meridian.shared.bots.presentation.compose.VacationAvatar

@Composable
internal fun BotChatHeader(
	botId: String,
	onIntent: (BotChatIntent) -> Unit,
) {
	val border = palette.borderDefault
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.bar)
			.drawBehind {
				val stroke = 1.dp.toPx()
				drawLine(border, Offset(0f, size.height), Offset(size.width, size.height), stroke)
			}
			.padding(horizontal = 12.dp, vertical = 10.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		Image(
			painter = painterResource(R.drawable.ic_bot_back),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier
				.size(24.dp)
				.clickable { onIntent(BotChatIntent.Back) }
				.padding(4.dp),
		)

		BotChatTitle(
			botId = botId,
			modifier = Modifier.weight(1f),
			onIntent = onIntent,
		)
	}
}

@Composable
private fun BotChatTitle(
	botId: String,
	onIntent: (BotChatIntent) -> Unit,
	modifier: Modifier = Modifier,
) {
	Row(
		modifier = modifier.clickable { onIntent(BotChatIntent.OpenCard) },
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		if (botId == Bot(bot = "jira").bot) {
			AtlassianAvatar(size = 40)
		} else if (botId == Bot(bot = "vacation").bot) {
			VacationAvatar(size = 40)
		} else if (botId == Bot(bot = "conference").bot) {
			ConferenceAvatar(size = 40)
		} else if (botId == Bot(bot = "recordings").bot) {
			RecordingsAvatar(size = 40)
		} else {
			GithubBotAvatar(size = 40)
		}
		Column {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(6.dp),
			) {
				Image(
					painter = painterResource(R.drawable.ic_bot),
					contentDescription = null,
					modifier = Modifier.size(16.dp),
				)

				Text(
					text = when (botId) {
						Bot(bot = "jira").bot -> stringResource(R.string.bot_jira_title)
						Bot(bot = "vacation").bot -> stringResource(R.string.bot_vacation_title)
						Bot(bot = "conference").bot -> stringResource(R.string.bot_conference_title)
						Bot(bot = "recordings").bot -> stringResource(R.string.bot_recordings_title)
						else -> stringResource(R.string.bot_title)
					},
					style = MeridianType.bodyDefault,
					color = palette.textPrimary,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
			}

			Text(
				text = stringResource(R.string.bot_subtitle),
				style = MeridianType.captionSmall,
				color = palette.textSecondary,
			)
		}
	}
}