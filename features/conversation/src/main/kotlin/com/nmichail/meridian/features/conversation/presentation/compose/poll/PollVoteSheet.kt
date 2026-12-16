package com.nmichail.meridian.features.conversation.presentation.compose.poll

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.features.conversation.presentation.ConversationIntent
import com.nmichail.meridian.features.conversation.presentation.ConversationState
import com.nmichail.meridian.features.conversation.presentation.PollVoter
import com.nmichail.meridian.features.conversation.presentation.compose.component.messageClock
import com.nmichail.meridian.component.ui.R as UiR

@Composable
internal fun PollVoteSheet(
	state: ConversationState.Content,
	onIntent: (ConversationIntent) -> Unit,
) {
	val pollId = state.votesPollId ?: return
	val line = state.lines.firstOrNull { item -> item.id == pollId } ?: return
	val poll = line.poll ?: return
	val votes = state.pollVotes[pollId]
	val closed = votes?.closed == true
	val canFinish = line.mine && !closed
	val voters = votes?.voters.orEmpty()

	var askFinish by remember { mutableStateOf(false) }

	Dialog(
		onDismissRequest = { onIntent(ConversationIntent.DismissPollVotes) },
		properties = DialogProperties(
			usePlatformDefaultWidth = false,
			decorFitsSystemWindows = false,
		),
	) {
		val view = LocalView.current
		val page = palette.page
		SideEffect {
			val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
			window.statusBarColor = page.toArgb()
			window.navigationBarColor = page.toArgb()
		}
		Column(
			modifier = Modifier
				.fillMaxSize()
				.background(page)
				.statusBarsPadding()
				.navigationBarsPadding(),
		) {
			PollVotesBar(
				total = voters.size,
				onClose = { onIntent(ConversationIntent.DismissPollVotes) },
			)
			PollVotesBody(
				options = poll.options,
				voters = voters,
				modifier = Modifier.weight(1f),
			)
			if (canFinish) {
				PollFinishButton(
					onClick = { askFinish = true },
					modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
				)
			}
		}
	}

	if (askFinish) {
		PollFinishAsk(
			onConfirm = {
				onIntent(ConversationIntent.FinishPoll(pollId = pollId))
			},
			onCancel = { askFinish = false },
		)
	}
}

@Composable
private fun PollVotesBody(
	options: List<String>,
	voters: List<PollVoter>,
	modifier: Modifier = Modifier,
) {
	Column(
		modifier = modifier
			.fillMaxWidth()
			.verticalScroll(rememberScrollState())
			.padding(horizontal = 20.dp)
			.padding(top = 16.dp, bottom = 12.dp),
		verticalArrangement = Arrangement.spacedBy(20.dp),
	) {
		options.forEachIndexed { index, option ->
			val optionVoters = voters.filter { voter -> voter.option == index }
			if (optionVoters.isEmpty()) {
				return@forEachIndexed
			}
			PollOptionVotes(option = option, voters = optionVoters)
		}
	}
}

@Composable
private fun PollFinishButton(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	Text(
		text = stringResource(R.string.conversation_poll_finish),
		style = MeridianType.bodyName,
		color = palette.textOnAccent,
		textAlign = TextAlign.Center,
		modifier = modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(16.dp))
			.background(palette.accentButton)
			.clickable(onClick = onClick)
			.padding(vertical = 16.dp),
	)
}

@Composable
private fun PollVotesBar(total: Int, onClose: () -> Unit) {
	val title = if (singularRu(total)) {
		stringResource(R.string.conversation_poll_votes_title, total)
	} else {
		stringResource(R.string.conversation_poll_votes_title_many, total)
	}

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 12.dp, vertical = 10.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Box(
			modifier = Modifier
				.size(44.dp)
				.clickable(onClick = onClose),
			contentAlignment = Alignment.Center,
		) {
			Image(
				painter = painterResource(UiR.drawable.ic_close),
				contentDescription = null,
				colorFilter = ColorFilter.tint(palette.textSecondary),
				modifier = Modifier.size(14.dp),
			)
		}
		Text(
			text = title,
			style = MeridianType.bodyName,
			color = palette.textPrimary,
			textAlign = TextAlign.Center,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)
		Spacer(modifier = Modifier.size(44.dp))
	}
}

@Composable
private fun PollOptionVotes(
	option: String,
	voters: List<PollVoter>,
) {
	Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
		Text(
			text = option,
			style = MeridianType.bodyName,
			color = palette.textPrimary,
			maxLines = 2,
			overflow = TextOverflow.Ellipsis,
		)
		voters.forEach { voter ->
			PollVoterCard(voter = voter)
		}
	}
}

@Composable
private fun PollVoterCard(voter: PollVoter) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(18.dp))
			.background(palette.surface)
			.padding(horizontal = 12.dp, vertical = 10.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		PollVoteFace(name = voter.name, photoId = voter.photoId)
		Column(
			modifier = Modifier.weight(1f),
			verticalArrangement = Arrangement.spacedBy(2.dp),
		) {
			Text(
				text = voter.name,
				style = MeridianType.bodyName,
				color = palette.textPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
			val clock = messageClock(voter.sentAt)
			if (clock.isNotEmpty()) {
				Text(
					text = clock,
					style = MeridianType.captionDefault,
					color = palette.textSecondary,
				)
			}
		}
	}
}

@Composable
private fun PollVoteFace(name: String, photoId: String) {
	if (name.isBlank()) {
		Box(
			modifier = Modifier
				.size(44.dp)
				.clip(CircleShape)
				.background(palette.field),
			contentAlignment = Alignment.Center,
		) {
			Image(
				painter = painterResource(UiR.drawable.ic_tab_profile),
				contentDescription = null,
				colorFilter = ColorFilter.tint(palette.textSecondary),
				modifier = Modifier.size(24.dp),
			)
		}
		return
	}

	PhotoFace(
		name = name,
		photoId = photoId,
		size = 44.dp,
		style = MeridianType.bodySmall,
	)
}
