package com.nmichail.meridian.features.bots.botcard.presentation.compose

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.button.MUiButton
import com.nmichail.meridian.component.ui.button.model.MUiButtonModel
import com.nmichail.meridian.component.ui.button.model.MUiButtonStyle
import com.nmichail.meridian.component.ui.error.MUiErrorInPlace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.bots.botcard.R
import com.nmichail.meridian.features.bots.botcard.presentation.BotCardIntent
import com.nmichail.meridian.features.bots.botcard.presentation.BotCardState
import com.nmichail.meridian.shared.bots.domain.entity.Bot
import com.nmichail.meridian.shared.bots.presentation.compose.AtlassianAvatar
import com.nmichail.meridian.shared.bots.presentation.compose.ConferenceAvatar
import com.nmichail.meridian.shared.bots.presentation.compose.GithubBotAvatar
import com.nmichail.meridian.shared.bots.presentation.compose.RecordingsAvatar
import com.nmichail.meridian.shared.bots.presentation.compose.VacationAvatar
import com.nmichail.meridian.shared.bots.domain.entity.BotCommand
import kotlinx.coroutines.flow.StateFlow

@Composable
fun BotCardScreen(
	state: StateFlow<BotCardState>,
	botId: String,
	onIntent: (BotCardIntent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) {
		onIntent(BotCardIntent.Load(botId))
	}

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		when (val current = uiState) {
			BotCardState.Initial,
			BotCardState.Loading,
			-> Unit

			is BotCardState.Error -> MUiErrorInPlace(
				message = stringResource(current.message),
				retry = stringResource(UiR.string.error_retry),
				back = stringResource(UiR.string.error_back),
				onRetry = { onIntent(BotCardIntent.Load(botId)) },
				onBack = { onIntent(BotCardIntent.Back) },
				modifier = Modifier.align(Alignment.Center),
			)

			is BotCardState.Content -> BotCardContent(card = current, onIntent = onIntent)
		}
	}
}

@Composable
private fun BotCardContent(
	card: BotCardState.Content,
	onIntent: (BotCardIntent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState()),
	) {
		BotCardToolbar(onIntent)

		Column(
			modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			BotIdentity(card)
			BotStartButton(card, onIntent)
			BotInfoCard(label = stringResource(R.string.bot_description_label), text = card.description)
			Text(
				text = stringResource(R.string.bot_commands),
				modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 6.dp),
				style = MeridianType.bodySmall.copy(fontWeight = FontWeight.Bold),
				color = palette.textPrimary,
			)
			BotCommands(card.commands, onIntent)
		}
	}
}

@Composable
private fun BotCardToolbar(onIntent: (BotCardIntent) -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 8.dp, vertical = 6.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Image(
			painter = painterResource(R.drawable.ic_bot_back),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier
				.size(24.dp)
				.clickable { onIntent(BotCardIntent.Back) }
				.padding(4.dp),
		)
	}
}

@Composable
private fun BotIdentity(card: BotCardState.Content) {
	Column(
		modifier = Modifier.fillMaxWidth(),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(6.dp),
	) {
		if (card.botId == Bot(bot = "jira").bot) {
			AtlassianAvatar(size = 88)
		} else if (card.botId == Bot(bot = "vacation").bot) {
			VacationAvatar(size = 88)
		} else if (card.botId == Bot(bot = "conference").bot) {
			ConferenceAvatar(size = 88)
		} else if (card.botId == Bot(bot = "recordings").bot) {
			RecordingsAvatar(size = 88)
		} else {
			GithubBotAvatar(size = 88)
		}
		Text(text = card.title, style = MeridianType.titleSection, color = palette.textPrimary, textAlign = TextAlign.Center)
		Text(text = card.subtitle, style = MeridianType.bodySmall, color = palette.textSecondary, textAlign = TextAlign.Center)
	}
}

@Composable
private fun BotStartButton(
	card: BotCardState.Content,
	onIntent: (BotCardIntent) -> Unit,
) {
	val label = if (card.started) R.string.bot_open_chat else R.string.bot_start
	MUiButton(
		model = MUiButtonModel(style = MUiButtonStyle.Primary, label = stringResource(label)),
		onClick = { onIntent(BotCardIntent.Start) },
		modifier = Modifier.fillMaxWidth(),
	)
}

@Composable
private fun BotInfoCard(label: String, text: String) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(20.dp))
			.background(palette.surface)
			.padding(horizontal = 16.dp, vertical = 14.dp),
		verticalArrangement = Arrangement.spacedBy(4.dp),
	) {
		Text(text = label, style = MeridianType.bodySmall, color = palette.textSecondary)
		Text(text = text, style = MeridianType.bodyRegular, color = palette.textPrimary)
	}
}

@Composable
private fun BotCommands(
	commands: List<BotCommand>,
	onIntent: (BotCardIntent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(20.dp))
			.background(palette.surface),
	) {
		commands.forEach { command ->
			Row(
				modifier = Modifier
					.fillMaxWidth()
					.clickable { onIntent(BotCardIntent.Command(command.command)) }
					.padding(horizontal = 16.dp, vertical = 13.dp),
				horizontalArrangement = Arrangement.spacedBy(12.dp),
				verticalAlignment = Alignment.CenterVertically,
			) {
				Text(text = command.command, style = MeridianType.bodyRegular, color = palette.textPrimary)
				Text(text = command.hint, style = MeridianType.bodySmall, color = palette.textSecondary)
			}
		}
	}
}