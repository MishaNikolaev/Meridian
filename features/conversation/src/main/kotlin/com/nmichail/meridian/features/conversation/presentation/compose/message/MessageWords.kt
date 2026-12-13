package com.nmichail.meridian.features.conversation.presentation.compose.message

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.presentation.ConversationIntent
import com.nmichail.meridian.features.conversation.presentation.compose.poll.LocalTallies
import com.nmichail.meridian.features.conversation.presentation.compose.poll.PollCard
import com.nmichail.meridian.shared.voice.presentation.compose.VoiceNote
import com.nmichail.meridian.features.conversation.presentation.file.mediaType
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine

@Composable
internal fun MessageWords(
	line: ChatLine,
	spoken: String,
	photo: Boolean,
	withText: Boolean,
	color: Color,
	reserve: Dp,
	mine: Boolean,
	continued: Boolean,
	onOpen: () -> Unit,
	onIntent: (ConversationIntent) -> Unit,
) {
	val poll = if (line.deleted) null else line.poll
	val tally = LocalTallies.current[line.id]
	val caption = photo && withText
	val voice = line.fileName.startsWith("voice") && line.fileType.mediaType().startsWith("audio/")

	Column(
		modifier = Modifier.padding(end = if (photo || voice) 0.dp else reserve),
	) {
		if (poll != null) {
			PollCard(
				question = poll.question,
				description = poll.description,
				options = poll.options,
				counts = tally?.counts.orEmpty(),
				picked = tally?.mine ?: -1,
				correct = poll.correct,
				solution = poll.solution,
				voters = tally?.voters.orEmpty(),
				anonymous = poll.anonymous,
				onPick = { index ->
					onIntent(ConversationIntent.Vote(pollId = line.id, option = index, question = poll.question))
				},
			)
		} else if (photo) {
			MessagePicture(fileId = line.fileId, onOpen = onOpen)
		} else if (voice) {
			VoiceNote(
				name = line.fileName,
				fileId = line.fileId,
				loudness = line.loudness,
				onPlay = onOpen,
				onRead = { onIntent(ConversationIntent.ReadVoice(fileId = line.fileId)) },
			)
		} else if (line.fileName.isNotEmpty()) {
			FileCard(line = line, title = bubbleMark(mine), onOpen = onOpen)
		}

		if (poll == null && withText) {
			Spoken(
				spoken = spoken,
				color = color,
				caption = caption,
				mine = mine,
				continued = continued,
				reserve = reserve,
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun Spoken(
	spoken: String,
	color: Color,
	caption: Boolean,
	mine: Boolean,
	continued: Boolean,
	reserve: Dp,
	onIntent: (ConversationIntent) -> Unit,
) {
	val bubble = when {
		!caption -> Modifier
		mine -> outgoingBubble()
		else -> incomingBubble(continued)
	}

	Column(
		modifier = Modifier
			.fillMaxWidth()
			.then(if (caption) Modifier.captionLift() else Modifier)
			.then(bubble)
			.padding(end = if (caption) reserve else 0.dp),
	) {
		SpokenText(
			text = spoken,
			color = color,
			mine = mine,
			onLink = { url -> onIntent(ConversationIntent.OpenLink(url)) },
		)
	}
}

private fun Modifier.captionLift(): Modifier = layout { measurable, constraints ->
	val placeable = measurable.measure(constraints)
	val overlap = 14.dp.roundToPx()
	val height = (placeable.height - overlap).coerceAtLeast(0)
	layout(width = placeable.width, height = height) {
		placeable.place(x = 0, y = -overlap)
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