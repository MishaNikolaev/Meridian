package com.nmichail.meridian.features.conversation.presentation.compose.poll

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.features.conversation.presentation.ConversationIntent

private const val MAX_OPTIONS = 12

@Composable
internal fun OpenPoll(
	open: Boolean,
	onClose: () -> Unit,
	onIntent: (ConversationIntent) -> Unit,
) {
	if (!open) {
		return
	}

	PollScreen(
		onClose = onClose,
		onSend = { question, description, options, anonymous, revote ->
			onIntent(
				ConversationIntent.SendPoll(
					question = question,
					description = description,
					options = options,
					correct = -1,
					solution = "",
					anonymous = anonymous,
					revote = revote,
				),
			)
			onClose()
		},
	)
}

@Composable
internal fun PollScreen(
	onClose: () -> Unit,
	onSend: (String, String, List<String>, Boolean, Boolean) -> Unit,
) {
	var question by remember { mutableStateOf("") }
	var description by remember { mutableStateOf("") }
	var options by remember { mutableStateOf(listOf("")) }
	var showVoters by remember { mutableStateOf(true) }
	var multiple by remember { mutableStateOf(false) }
	var revote by remember { mutableStateOf(true) }
	val ready = question.isNotBlank() && options.count { option -> option.isNotBlank() } >= 2

	BackHandler(onBack = onClose)

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page)
			.imePadding(),
	) {
		PollBar(onClose = onClose)

		PollForm(
			question = question,
			description = description,
			options = options,
			showVoters = showVoters,
			multiple = multiple,
			revote = revote,
			onQuestion = { question = it },
			onDescription = { description = it },
			onOptions = { options = it },
			onShowVoters = { showVoters = !showVoters },
			onMultiple = { multiple = !multiple },
			onRevote = { revote = !revote },
			modifier = Modifier.weight(1f),
		)

		PollSend(ready = ready) {
			onSend(
				question.trim(),
				description.trim(),
				options.map { option -> option.trim() }.filter { option -> option.isNotEmpty() },
				!showVoters,
				revote,
			)
		}
	}
}

@Composable
private fun PollForm(
	question: String,
	description: String,
	options: List<String>,
	showVoters: Boolean,
	multiple: Boolean,
	revote: Boolean,
	onQuestion: (String) -> Unit,
	onDescription: (String) -> Unit,
	onOptions: (List<String>) -> Unit,
	onShowVoters: () -> Unit,
	onMultiple: () -> Unit,
	onRevote: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val remaining = (MAX_OPTIONS - options.size).coerceAtLeast(0)

	Column(
		modifier = modifier
			.verticalScroll(rememberScrollState())
			.padding(horizontal = 16.dp)
			.padding(top = 12.dp, bottom = 16.dp),
		verticalArrangement = Arrangement.spacedBy(16.dp),
	) {
		PollCard {
			PollField(
				value = question,
				hint = stringResource(R.string.conversation_poll_ask),
				onValue = onQuestion,
			)
		}

		PollOptionsBlock(
			options = options,
			remaining = remaining,
			onOptions = onOptions,
		)

		Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
			PollSectionTitle(text = stringResource(R.string.conversation_poll_design))
			PollCard {
				PollField(
					value = description,
					hint = stringResource(R.string.conversation_poll_description),
					onValue = onDescription,
				)
			}
		}
		Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
			PollSectionTitle(text = stringResource(R.string.conversation_poll_settings))

			PollCard {
				PollSwitchRow(
					title = stringResource(R.string.conversation_poll_show_voters),
					checked = showVoters,
					onClick = onShowVoters,
				)

				HorizontalDivider(color = palette.field, thickness = 1.dp)

				PollSwitchRow(
					title = stringResource(R.string.conversation_poll_multiple),
					checked = multiple,
					onClick = onMultiple,
				)
				HorizontalDivider(color = palette.field, thickness = 1.dp)
				PollSwitchRow(
					title = stringResource(R.string.conversation_poll_revote),
					checked = revote,
					onClick = onRevote,
				)
			}
		}
	}
}

@Composable
private fun PollOptionsBlock(
	options: List<String>,
	remaining: Int,
	onOptions: (List<String>) -> Unit,
) {
	Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
		PollSectionTitle(text = stringResource(R.string.conversation_poll_options))

		PollCard {
			options.forEachIndexed { index, option ->
				if (index > 0) {
					HorizontalDivider(color = palette.field, thickness = 1.dp)
				}

				PollOptionRow(
					value = option,
					onValue = { text ->
						onOptions(options.mapIndexed { item, value -> if (item == index) text else value })
					},
					onRemove = if (options.size > 1) {
						{
							onOptions(
								options.filterIndexed { item, _ -> item != index }.ifEmpty { listOf("") },
							)
						}
					} else {
						null
					},
				)
			}

			if (options.size < MAX_OPTIONS) {
				HorizontalDivider(color = palette.field, thickness = 1.dp)

				PollAddRow(onClick = { onOptions(options + "") })
			}
		}
		if (remaining > 0) {
			Text(
				text = stringResource(R.string.conversation_poll_more, remaining),
				style = MeridianType.captionSmall,
				color = palette.textSecondary,
				modifier = Modifier.padding(horizontal = 4.dp),
			)
		}
	}
}
