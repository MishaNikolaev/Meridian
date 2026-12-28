package com.nmichail.meridian.features.conversation.presentation.compose.message

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.nmichail.meridian.component.ui.swipe.MUiSwipeReply
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.catalog.CatalogAvatar
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.component.ui.theme.select
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.features.conversation.presentation.file.photoOnly
import com.nmichail.meridian.features.conversation.presentation.file.photoWithText
import com.nmichail.meridian.features.conversation.presentation.compose.component.messageClock
import com.nmichail.meridian.features.conversation.presentation.ConversationIntent
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.domain.entity.ChatReaction

@Composable
internal fun DayPill(label: String) {
	Box(
		modifier = Modifier
			.fillMaxWidth()
			.padding(top = 4.dp, bottom = 10.dp),
		contentAlignment = Alignment.Center,
	) {
		Text(
			text = label,
			style = MeridianType.captionSmall,
			color = palette.textSecondary,
			modifier = Modifier
				.clip(RoundedCornerShape(12.dp))
				.background(palette.surface)
				.padding(horizontal = 10.dp, vertical = 3.dp),
		)
	}
}

@Composable
internal fun MessageRow(
	chatId: String,
	channel: Boolean,
	line: ChatLine,
	continued: Boolean,
	selected: Boolean,
	reactions: Set<String>,
	viewers: List<ChatReaction>,
	corporate: Boolean,
	comments: Int,
	onReactions: (() -> Unit)?,
	onQuote: (String, String) -> Unit,
	onIntent: (ConversationIntent) -> Unit,
	focused: Boolean = false,
) {
	if (line.service) {
		ServiceNote(text = line.text)
		return
	}

	val author = line.author
		?.takeIf { it.isNotBlank() }
		?: stringResource(R.string.conversation_you)

	val quoted = if (line.id == "hello") {
		stringResource(R.string.conversation_greeting)
	} else {
		line.poll?.question ?: line.text
	}

	MUiSwipeReply(
		enabled = !line.deleted,
		onReply = {
			onIntent(
				ConversationIntent.StartReply(
					author = author,
					text = quoted,
				),
			)
		},
	) {
		val deletion = rememberPixelDeletion(line)

		if (deletion.line.mine) {
			Outgoing(
				line = deletion.line,
				deletion = deletion,
				selected = selected,
				focused = focused,
				reactions = reactions,
				viewers = viewers,
				corporate = corporate,
				comments = comments,
				onReactions = onReactions,
				onQuote = onQuote,
				onIntent = onIntent,
			)
		} else {
			Incoming(
				chatId = chatId,
				channel = channel,
				line = deletion.line,
				deletion = deletion,
				continued = continued,
				selected = selected,
				focused = focused,
				reactions = reactions,
				viewers = viewers,
				corporate = corporate,
				comments = comments,
				onReactions = onReactions,
				onQuote = onQuote,
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun ServiceNote(text: String) {
	Box(
		modifier = Modifier
			.fillMaxWidth()
			.padding(vertical = 4.dp),
		contentAlignment = Alignment.Center,
	) {
		Text(
			text = text,
			style = MeridianType.captionSmall,
			color = palette.textSecondary,
			textAlign = TextAlign.Center,
			modifier = Modifier
				.clip(RoundedCornerShape(12.dp))
				.background(palette.field)
				.padding(horizontal = 10.dp, vertical = 4.dp),
		)
	}
}

@Suppress("LongMethod")
@Composable
private fun Incoming(
	chatId: String,
	channel: Boolean,
	line: ChatLine,
	deletion: PixelDeletion,
	continued: Boolean,
	selected: Boolean,
	focused: Boolean,
	reactions: Set<String>,
	viewers: List<ChatReaction>,
	corporate: Boolean,
	comments: Int,
	onReactions: (() -> Unit)?,
	onQuote: (String, String) -> Unit,
	onIntent: (ConversationIntent) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(
				select(
					active = selected || focused,
					on = palette.accentPrimary.copy(alpha = 0.14f),
					off = Color.Transparent,
				),
			)
			.padding(horizontal = 10.dp).pressMessage(line.id, onIntent),
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		verticalAlignment = if (selected) Alignment.CenterVertically else Alignment.Bottom,
	) {
		if (selected) {
			SelectionCheck()
		} else {
			AuthorMark(chatId = chatId, channel = channel, line = line)
		}

		val photoOnly = line.photoOnly()
		val photoWithText = line.photoWithText()
		val photo = photoOnly || photoWithText
		val poll = line.poll != null
		val forwarded = !line.forwardFrom.isNullOrBlank()
		val wrapped = !photo || forwarded

		DeletingBubble(
			deletion = deletion,
			modifier = Modifier
				.widthIn(
					min = if (poll) 240.dp else 0.dp,
					max = if (photo) 280.dp else 272.dp,
				)
				.then(
					if (photo) {
						Modifier.widthIn(max = 280.dp)
					} else {
						Modifier.width(IntrinsicSize.Max)
					},
				)
				.then(if (wrapped) incomingBubble(continued) else Modifier),
		) {
		Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
			val author = line.author

			if (!author.isNullOrBlank() && !photo) {
				MessageAuthor(author = author, corporate = corporate)
			}

			MessageForwarded(line = line, outgoing = false)

			MessageQuote(line = line, corporate = corporate, mine = false, onOpen = onQuote)

			MessageText(
				line = line,
				color = palette.textPrimary,
				meta = palette.textSecondary,
				checked = false,
				mine = false,
				clock = line.clockOnText(viewers, reactions, comments),
				viewers = viewers,
				reactions = reactions,
				comments = comments,
				onReactions = onReactions,
				onIntent = onIntent,
				wrapped = wrapped && photo,
			)

			if (!photo) {
				ReactionsAndComments(
					line = line,
					viewers = viewers,
					reactions = reactions,
					comments = comments,
					mine = false,
					meta = palette.textSecondary,
					checked = false,
					onReactions = onReactions,
					onIntent = onIntent,
				)
			}
		}
		}
	}
}

@Suppress("LongMethod")
@Composable
private fun Outgoing(
	line: ChatLine,
	deletion: PixelDeletion,
	selected: Boolean,
	focused: Boolean,
	reactions: Set<String>,
	viewers: List<ChatReaction>,
	corporate: Boolean,
	comments: Int,
	onReactions: (() -> Unit)?,
	onQuote: (String, String) -> Unit,
	onIntent: (ConversationIntent) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(
				select(
					active = selected || focused,
					on = palette.accentPrimary.copy(alpha = 0.14f),
					off = Color.Transparent,
				),
			)
			.padding(horizontal = 10.dp)
			.pressMessage(line.id, onIntent),
		verticalAlignment = if (selected) Alignment.CenterVertically else Alignment.Bottom,
	) {
		if (selected) {
			SelectionCheck()
		}

		Spacer(modifier = Modifier.weight(1f))

		val photoOnly = line.photoOnly()
		val photoWithText = line.photoWithText()
		val photo = photoOnly || photoWithText
		val poll = line.poll != null
		val forwarded = !line.forwardFrom.isNullOrBlank()
		val wrapped = !photo || forwarded

		DeletingBubble(
			deletion = deletion,
			modifier = Modifier
				.widthIn(
					min = if (poll) 240.dp else 0.dp,
					max = if (photo) 280.dp else 272.dp,
				)
				.then(
					if (photo) {
						Modifier.widthIn(max = 280.dp)
					} else {
						Modifier.width(IntrinsicSize.Max)
					},
				)
				.then(if (wrapped) outgoingBubble() else Modifier),
		) {
		Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
			MessageForwarded(line = line, outgoing = true)

			MessageQuote(line = line, corporate = corporate, mine = true, onOpen = onQuote)

			MessageText(
				line = line,
				color = palette.chatOutgoingText,
				meta = palette.chatOutgoingText,
				checked = true,
				mine = true,
				clock = line.clockOnText(viewers, reactions, comments),
				viewers = viewers,
				reactions = reactions,
				comments = comments,
				onReactions = onReactions,
				onIntent = onIntent,
				wrapped = wrapped && photo,
			)

			if (!photo) {
				ReactionsAndComments(
					line = line,
					viewers = viewers,
					reactions = reactions,
					comments = comments,
					mine = true,
					meta = palette.chatOutgoingText,
					checked = true,
					onReactions = onReactions,
					onIntent = onIntent,
				)
			}
		}
		}
	}
}

@Suppress("CyclomaticComplexMethod")
@Composable
private fun ReactionsAndComments(
	line: ChatLine,
	viewers: List<ChatReaction>,
	reactions: Set<String>,
	comments: Int,
	mine: Boolean,
	meta: Color,
	checked: Boolean,
	onReactions: (() -> Unit)?,
	onIntent: (ConversationIntent) -> Unit,
	photo: Boolean = false,
) {
	if (comments > 0) {
		MessageComments(
			count = comments,
			mine = mine,
			lineId = line.id,
			onIntent = onIntent,
			photo = photo,
		)
	}

	if (!line.deleted && (viewers.isNotEmpty() || reactions.isNotEmpty())) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(
					start = if (photo) 12.dp else 0.dp,
					end = if (photo) 12.dp else 0.dp,
					top = if (comments > 0 || photo) 8.dp else 0.dp,
					bottom = if (photo) 8.dp else 0.dp,
				),
			verticalAlignment = Alignment.Top,
			horizontalArrangement = Arrangement.spacedBy(8.dp),
		) {
			Box(modifier = Modifier.weight(1f)) {
				MessageReactions(
					viewers = viewers,
					reactions = reactions,
					mine = mine,
					onReactions = onReactions,
				)
			}

			Meta(
				time = messageClock(line.sentAt),
				color = meta,
				checked = checked,
				edited = line.edited && !line.deleted,
			)
		}
		return
	}

	if (comments == 0 || line.deleted) {
		return
	}

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = if (photo) 12.dp else 0.dp, vertical = if (photo) 8.dp else 0.dp),
		horizontalArrangement = Arrangement.End,
	) {
		Meta(
			time = messageClock(line.sentAt),
			color = meta,
			checked = checked,
			edited = line.edited && !line.deleted,
		)
	}
}

@Composable
private fun MessageText(
	line: ChatLine,
	color: Color,
	meta: Color,
	checked: Boolean,
	mine: Boolean,
	clock: Boolean,
	viewers: List<ChatReaction>,
	reactions: Set<String>,
	comments: Int,
	onReactions: (() -> Unit)?,
	onIntent: (ConversationIntent) -> Unit,
	wrapped: Boolean = false,
) {
	val reserve = textReserve(clock = clock, edited = line.edited && !line.deleted)
	val text = if (line.id == "hello") stringResource(R.string.conversation_greeting) else line.text
	val photo = line.photoOnly() || line.photoWithText()
	val withText = text.isNotEmpty() && text != line.fileName
	val photoExtras = comments > 0 || viewers.isNotEmpty() || reactions.isNotEmpty()
	val openFile = {
		onIntent(
			ConversationIntent.OpenFile(
				fileId = line.fileId,
				fileName = line.fileName,
				fileType = line.fileType,
			),
		)
	}

	Box(modifier = if (photo) Modifier else Modifier.fillMaxWidth()) {
		MessageWords(
			line = line,
			text = text,
			photo = photo,
			withText = withText,
			color = color,
			reserve = reserve,
			mine = mine,
			onOpen = openFile,
			onIntent = onIntent,
			wrapped = wrapped,
			photoFooter = if (photo && photoExtras) {
				{
					ReactionsAndComments(
						line = line,
						viewers = viewers,
						reactions = reactions,
						comments = comments,
						mine = mine,
						meta = meta,
						checked = checked,
						onReactions = onReactions,
						onIntent = onIntent,
						photo = true,
					)
				}
			} else {
				null
			},
		)

		if (clock) {
			MessageClock(
				line = line,
				meta = meta,
				checked = checked,
				photo = photo,
				withText = withText,
				modifier = Modifier.align(Alignment.BottomEnd),
			)
		}
	}
}

@Composable
private fun MessageAuthor(author: String, corporate: Boolean) {
	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(4.dp),
	) {
		if (corporate) {
			Image(
				painter = painterResource(UiR.drawable.ic_building),
				contentDescription = null,
				modifier = Modifier.size(14.dp),
			)
		}

		Text(
			text = author,
			style = MeridianType.bodyRegular.copy(fontWeight = FontWeight.SemiBold),
			color = palette.textPrimary,
		)
	}
}

@Composable
internal fun Meta(
	time: String,
	color: Color,
	checked: Boolean,
	edited: Boolean,
	modifier: Modifier = Modifier,
) {
	Row(
		modifier = modifier,
		horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
		verticalAlignment = Alignment.CenterVertically,
	) {
		if (edited) {
			Text(
				text = stringResource(R.string.conversation_edited),
				style = MeridianType.chatMeta,
				color = color,
			)
		}

		Text(
			text = time,
			style = MeridianType.chatMeta,
			color = color,
		)

		if (checked) {
			Image(
				painter = painterResource(R.drawable.ic_done_all),
				contentDescription = null,
				modifier = Modifier.size(14.dp),
				colorFilter = ColorFilter.tint(color),
			)
		}
	}
}

@Composable
private fun AuthorMark(chatId: String, channel: Boolean, line: ChatLine) {
	if (channel) {
		CatalogAvatar(
			chatId = chatId,
			size = 32.dp,
			style = MeridianType.captionSmall,
		)

		return
	}

	PhotoFace(
		name = line.author.orEmpty(),
		photoId = line.authorPhoto,
		size = 32.dp,
		style = MeridianType.captionSmall,
	)
}
