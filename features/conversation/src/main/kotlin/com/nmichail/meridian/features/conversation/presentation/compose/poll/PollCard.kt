package com.nmichail.meridian.features.conversation.presentation.compose.poll

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.features.conversation.presentation.PollVoter

private val PollMinWidth = 240.dp

@Composable
internal fun PollCard(
	question: String,
	description: String,
	options: List<String>,
	counts: List<Int>,
	picked: Int,
	correct: Int,
	solution: String,
	voters: List<PollVoter>,
	anonymous: Boolean,
	revote: Boolean,
	closed: Boolean,
	canFinish: Boolean,
	onPick: (Int) -> Unit,
	onOpenVotes: () -> Unit,
) {
	val padded = options.indices.map { index -> counts.getOrElse(index) { 0 } }
	val total = padded.sum()
	val voted = picked >= 0 || closed
	val revealed = voted && correct >= 0
	var draft by remember { mutableIntStateOf(-1) }
	val accent = palette.accentPrimary
	val soft = palette.accentPrimarySoft

	Column(
		modifier = Modifier
			.widthIn(min = PollMinWidth)
			.fillMaxWidth(),
		verticalArrangement = Arrangement.spacedBy(10.dp),
	) {
		PollHeader(question = question, description = description, voted = voted, closed = closed)
		PollChoices(
			options = options,
			padded = padded,
			voted = voted,
			picked = picked,
			revealed = revealed,
			correct = correct,
			anonymous = anonymous,
			revote = revote && !closed,
			voters = voters,
			accent = accent,
			soft = soft,
			draft = draft,
			onDraft = { draft = it },
			onPick = onPick,
		)
		if (revealed && picked != correct && solution.isNotEmpty()) {
			Text(
				text = solution,
				style = MeridianType.chatMeta,
				color = palette.textSecondary,
				modifier = Modifier.padding(horizontal = 2.dp),
			)
		}
		PollFooter(
			voted = voted,
			closed = closed,
			canFinish = canFinish,
			draft = draft,
			total = total,
			anonymous = anonymous,
			onPick = onPick,
			onOpenVotes = onOpenVotes,
		)
	}
}

@Composable
private fun PollHeader(question: String, description: String, voted: Boolean, closed: Boolean) {
	Text(text = question, style = MeridianType.bodyName, color = palette.textPrimary)
	if (description.isNotEmpty()) {
		Text(text = description, style = MeridianType.chatMeta, color = palette.textSecondary)
	}
	when {
		closed -> Text(
			text = stringResource(R.string.conversation_poll_finished),
			style = MeridianType.captionDefault,
			color = palette.textSecondary,
		)
		!voted -> Text(
			text = stringResource(R.string.conversation_poll_pick_one),
			style = MeridianType.captionDefault,
			color = palette.textSecondary,
		)
	}
}

@Composable
private fun PollChoices(
	options: List<String>,
	padded: List<Int>,
	voted: Boolean,
	picked: Int,
	revealed: Boolean,
	correct: Int,
	anonymous: Boolean,
	revote: Boolean,
	voters: List<PollVoter>,
	accent: Color,
	soft: Color,
	draft: Int,
	onDraft: (Int) -> Unit,
	onPick: (Int) -> Unit,
) {
	options.forEachIndexed { index, option ->
		val count = padded[index]
		if (voted) {
			PollResultRow(
				label = option,
				count = count,
				share = pollBarShare(padded.sum(), count, revealed, index, correct),
				selected = picked == index,
				faces = if (anonymous) {
					emptyList()
				} else {
					voters.filter { voter -> voter.option == index }
				},
				wash = pollBarColor(revealed, index, correct, picked, accent),
				track = soft,
				onClick = if (revote && index != picked) {
					{ onPick(index) }
				} else {
					null
				},
			)
		} else {
			PollPickRow(
				label = option,
				selected = draft == index,
				onClick = { onDraft(index) },
			)
		}
	}
}

@Composable
private fun PollFooter(
	voted: Boolean,
	closed: Boolean,
	canFinish: Boolean,
	draft: Int,
	total: Int,
	anonymous: Boolean,
	onPick: (Int) -> Unit,
	onOpenVotes: () -> Unit,
) {
	if (!voted && !closed) {
		PollAction(
			text = stringResource(R.string.conversation_poll_vote),
			enabled = draft >= 0,
			onClick = { onPick(draft) },
		)
		return
	}
	if (total <= 0 && !canFinish) {
		return
	}
	if (total > 0 || canFinish) {
		PollVotesLink(
			text = if (total > 0) votesLabel(total) else stringResource(R.string.conversation_poll_votes_title, 0),
			enabled = !anonymous || canFinish,
			onClick = onOpenVotes,
		)
	}
}

@Composable
private fun votesLabel(total: Int): String = if (singularRu(total)) {
	stringResource(R.string.conversation_poll_votes, total)
} else {
	stringResource(R.string.conversation_poll_votes_many, total)
}
