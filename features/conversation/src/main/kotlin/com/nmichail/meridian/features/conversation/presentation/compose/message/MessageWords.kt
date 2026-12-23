package com.nmichail.meridian.features.conversation.presentation.compose.message

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.presentation.ConversationIntent
import com.nmichail.meridian.features.conversation.presentation.compose.poll.LocalPollVotes
import com.nmichail.meridian.features.conversation.presentation.compose.poll.PollCard
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.presentation.mediaType
import com.nmichail.meridian.shared.voice.presentation.compose.VoiceNote

@Composable
private fun MessagePoll(line: ChatLine, onIntent: (ConversationIntent) -> Unit) {
	val poll = line.poll ?: return
	val votes = LocalPollVotes.current[line.id]
	val closed = votes?.closed == true
	PollCard(
		question = poll.question,
		description = poll.description,
		options = poll.options,
		counts = votes?.counts.orEmpty(),
		picked = votes?.picked ?: -1,
		correct = poll.correct,
		solution = poll.solution,
		voters = votes?.voters.orEmpty(),
		anonymous = poll.anonymous,
		revote = poll.revote,
		closed = closed,
		canFinish = line.mine && !closed,
		onPick = { index ->
			if (!closed) {
				onIntent(ConversationIntent.Vote(pollId = line.id, option = index, question = poll.question))
			}
		},
		onOpenVotes = { onIntent(ConversationIntent.OpenPollVotes(pollId = line.id)) },
	)
}

@Composable
internal fun MessageWords(
	line: ChatLine,
	text: String,
	photo: Boolean,
	withText: Boolean,
	color: Color,
	reserve: Dp,
	mine: Boolean,
	onOpen: () -> Unit,
	onIntent: (ConversationIntent) -> Unit,
	wrapped: Boolean = false,
	photoFooter: (@Composable () -> Unit)? = null,
) {
	val poll = if (line.deleted) null else line.poll
	val caption = photo && withText
	val voice = line.fileName.startsWith("voice") && line.fileType.mediaType().startsWith("audio/")

	Column(
		modifier = Modifier.padding(end = if (photo || voice) 0.dp else reserve),
	) {
		if (poll != null) {
			MessagePoll(line = line, onIntent = onIntent)
		} else if (photo) {
			PhotoBlock(
				fileId = line.fileId,
				text = text,
				caption = caption,
				color = color,
				mine = mine,
				reserve = reserve,
				wrapped = wrapped,
				onOpen = onOpen,
				onIntent = onIntent,
				footer = photoFooter,
			)
		} else {
			MessageAttach(
				line = line,
				voice = voice,
				color = color,
				onOpen = onOpen,
				onIntent = onIntent,
			)
		}

		if (poll == null && withText && !photo) {
			SpokenText(
				text = text,
				color = color,
				mine = mine,
				onLink = { url -> onIntent(ConversationIntent.OpenLink(url)) },
			)
		}
	}
}

@Composable
private fun MessageAttach(
	line: ChatLine,
	voice: Boolean,
	color: Color,
	onOpen: () -> Unit,
	onIntent: (ConversationIntent) -> Unit,
) {
	if (line.deleted) {
		return
	}
	if (voice) {
		VoiceNote(
			name = line.fileName,
			fileId = line.fileId,
			loudness = line.loudness,
			onPlay = onOpen,
			onRead = { onIntent(ConversationIntent.ReadVoice(fileId = line.fileId)) },
		)
		return
	}
	if (line.fileName.isNotEmpty()) {
		FileCard(line = line, title = color, onOpen = onOpen)
	}
}

@Composable
private fun PhotoBlock(
	fileId: String,
	text: String,
	caption: Boolean,
	color: Color,
	mine: Boolean,
	reserve: Dp,
	wrapped: Boolean,
	onOpen: () -> Unit,
	onIntent: (ConversationIntent) -> Unit,
	footer: (@Composable () -> Unit)?,
) {
	val card = !wrapped && (caption || footer != null)
	val frame = Modifier
		.clip(RoundedCornerShape(if (wrapped) 10.dp else 14.dp))
		.then(
			when {
				!card -> Modifier
				mine -> Modifier.background(
					brush = Brush.linearGradient(
						colors = listOf(palette.chatOutgoingStart, palette.chatOutgoingEnd),
						start = Offset(x = 0f, y = Float.POSITIVE_INFINITY),
						end = Offset(x = Float.POSITIVE_INFINITY, y = 0f),
					),
				)
				else -> Modifier.background(palette.chatIncoming)
			},
		)

	Column(modifier = frame) {
		MessagePicture(
			fileId = fileId,
			onOpen = onOpen,
			modifier = if (card || wrapped) Modifier else Modifier.clip(RoundedCornerShape(14.dp)),
		)

		if (caption) {
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.padding(
						start = 12.dp,
						end = (12.dp + reserve).coerceAtLeast(12.dp),
						top = 8.dp,
						bottom = if (footer == null) 8.dp else 4.dp,
					),
			) {
				SpokenText(
					text = text,
					color = color,
					mine = mine,
					onLink = { url -> onIntent(ConversationIntent.OpenLink(url)) },
				)
			}
		}

		footer?.invoke()
	}
}

@Composable
internal fun incomingBubble(continued: Boolean): Modifier = Modifier
	.clip(
		RoundedCornerShape(
			topStart = 18.dp,
			topEnd = 18.dp,
			bottomEnd = 18.dp,
			bottomStart = if (continued) 4.dp else 18.dp,
		),
	)
	.background(palette.chatIncoming)
	.padding(horizontal = 12.dp, vertical = 8.dp)

@Composable
internal fun outgoingBubble(): Modifier = Modifier
	.clip(
		RoundedCornerShape(
			topStart = 18.dp,
			topEnd = 18.dp,
			bottomStart = 18.dp,
			bottomEnd = 4.dp,
		),
	)
	.background(
		brush = Brush.linearGradient(
			colors = listOf(palette.chatOutgoingStart, palette.chatOutgoingEnd),
			start = Offset(x = 0f, y = Float.POSITIVE_INFINITY),
			end = Offset(x = Float.POSITIVE_INFINITY, y = 0f),
		),
	)
	.padding(horizontal = 12.dp, vertical = 8.dp)