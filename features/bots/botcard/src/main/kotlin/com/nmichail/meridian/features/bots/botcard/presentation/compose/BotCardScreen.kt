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
import com.nmichail.meridian.features.bots.botcard.presentation.BotCardStore
import com.nmichail.meridian.shared.bots.domain.entity.Bot
import com.nmichail.meridian.shared.bots.presentation.compose.AtlassianAvatar
import com.nmichail.meridian.shared.bots.presentation.compose.ConferenceAvatar
import com.nmichail.meridian.shared.bots.presentation.compose.GithubBotAvatar
import com.nmichail.meridian.shared.bots.presentation.compose.RecordingsAvatar
import com.nmichail.meridian.shared.bots.presentation.compose.VacationAvatar
import kotlinx.coroutines.flow.StateFlow

@Composable
fun BotCardScreen(
	state: StateFlow<BotCardStore.State>,
	onIntent: (BotCardStore.Intent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		when (val current = uiState) {
			BotCardStore.State.Initial,
			BotCardStore.State.Loading,
										  -> Unit

			is BotCardStore.State.Error   -> BotCardError(
				state = current,
				onIntent = onIntent,
			)

			is BotCardStore.State.Content -> BotCardContent(
				state = current,
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun BotCardError(
	state: BotCardStore.State.Error,
	onIntent: (BotCardStore.Intent) -> Unit,
) {
	Box(modifier = Modifier.fillMaxSize()) {
		MUiErrorInPlace(
			message = stringResource(state.message),
			retry = stringResource(UiR.string.error_retry),
			back = stringResource(UiR.string.error_back),
			onRetry = {
				onIntent(BotCardStore.Intent.Load(state.botId))
			},
			onBack = {
				onIntent(BotCardStore.Intent.Back)
			},
			modifier = Modifier.align(Alignment.Center),
		)
	}
}

@Composable
private fun BotCardContent(
	state: BotCardStore.State.Content,
	onIntent: (BotCardStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState()),
	) {
		BotCardToolbar(onIntent)

		Column(
			modifier = Modifier.padding(
				start = 16.dp,
				end = 16.dp,
				bottom = 16.dp
			),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			BotIdentity(state = state)
			BotStartButton(
				state = state,
				onIntent = onIntent,
			)
			BotInfoCard(
				label = stringResource(R.string.bot_description_label),
				text = state.description,
			)
			Text(
				text = stringResource(R.string.bot_commands),
				modifier = Modifier.padding(
					start = 16.dp,
					top = 14.dp,
					bottom = 6.dp
				),
				style = MeridianType.bodySmall.copy(fontWeight = FontWeight.Bold),
				color = palette.textPrimary,
			)
			BotCommands(
				state = state,
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun BotCardToolbar(onIntent: (BotCardStore.Intent) -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(
				horizontal = 8.dp,
				vertical = 6.dp
			),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Image(
			painter = painterResource(R.drawable.ic_bot_back),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier
				.size(24.dp)
				.clickable { onIntent(BotCardStore.Intent.Back) }
				.padding(4.dp),
		)
	}
}

@Composable
private fun BotIdentity(state: BotCardStore.State.Content) {
	Column(
		modifier = Modifier.fillMaxWidth(),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(6.dp),
	) {
		if (state.botId == Bot(bot = "jira").bot) {
			AtlassianAvatar(size = 88)
		} else if (state.botId == Bot(bot = "vacation").bot) {
			VacationAvatar(size = 88)
		} else if (state.botId == Bot(bot = "conference").bot) {
			ConferenceAvatar(size = 88)
		} else if (state.botId == Bot(bot = "recordings").bot) {
			RecordingsAvatar(size = 88)
		} else {
			GithubBotAvatar(size = 88)
		}

		Text(
			text = state.title,
			style = MeridianType.titleSection,
			color = palette.textPrimary,
			textAlign = TextAlign.Center
		)

		Text(
			text = state.subtitle,
			style = MeridianType.bodySmall,
			color = palette.textSecondary,
			textAlign = TextAlign.Center
		)
	}
}

@Composable
private fun BotStartButton(
	state: BotCardStore.State.Content,
	onIntent: (BotCardStore.Intent) -> Unit,
) {
	val label = if (state.started) R.string.bot_open_chat else R.string.bot_start
	MUiButton(
		model = MUiButtonModel(
			style = MUiButtonStyle.Primary,
			label = stringResource(label)
		),
		onClick = {
			onIntent(BotCardStore.Intent.Start)
		},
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
		Text(
			text = label,
			style = MeridianType.bodySmall,
			color = palette.textSecondary
		)

		Text(
			text = text,
			style = MeridianType.bodyRegular,
			color = palette.textPrimary
		)
	}
}

@Composable
private fun BotCommands(
	state: BotCardStore.State.Content,
	onIntent: (BotCardStore.Intent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(20.dp))
			.background(palette.surface),
	) {
		state.commands.forEach { command ->
			Row(
				modifier = Modifier
					.fillMaxWidth()
					.clickable {
						onIntent(BotCardStore.Intent.Command(command.command))
					}
					.padding(
						horizontal = 16.dp,
						vertical = 13.dp
					),
				horizontalArrangement = Arrangement.spacedBy(12.dp),
				verticalAlignment = Alignment.CenterVertically,
			) {
				Text(
					text = command.command,
					style = MeridianType.bodyRegular,
					color = palette.textPrimary
				)

				Text(
					text = command.hint,
					style = MeridianType.bodySmall,
					color = palette.textSecondary
				)
			}
		}
	}
}
