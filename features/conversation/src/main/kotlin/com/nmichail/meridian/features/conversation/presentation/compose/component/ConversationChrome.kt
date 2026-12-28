@file:Suppress("TooManyFunctions")

package com.nmichail.meridian.features.conversation.presentation.compose.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.catalog.CatalogAvatar
import com.nmichail.meridian.component.ui.initials.initials
import com.nmichail.meridian.component.ui.initials.markColor
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.features.conversation.presentation.ConversationIntent
import com.nmichail.meridian.features.conversation.presentation.ForwardContent
import com.nmichail.meridian.features.conversation.presentation.compose.message.voiceName
import com.nmichail.meridian.shared.voice.R as VoiceR

@Composable
internal fun ConversationBar(
	title: String,
	note: String,
	bot: Boolean,
	call: Boolean,
	channelId: String?,
	pinned: String?,
	pinnedIndex: Int = 1,
	pinnedCount: Int = 1,
	personId: String,
	photoId: String,
	onIntent: (ConversationIntent) -> Unit,
	onPinnedClick: () -> Unit = {},
) {
	val border = palette.borderDefault

	Column(
		modifier = Modifier
			.fillMaxWidth()
			.drawBehind {
				val stroke = 1.dp.toPx()

				drawLine(
					border,
					Offset(0f, size.height),
					Offset(size.width, size.height),
					stroke,
				)
			},
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.background(palette.bar)
				.padding(
					start = 10.dp,
					end = 12.dp,
					top = 10.dp,
					bottom = 10.dp
				),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(10.dp),
		) {
			BarIcon(UiR.drawable.ic_back, size = 16) {
				onIntent(ConversationIntent.NavigateBack)
			}

			PeerHeading(
				title = title,
				note = note,
				bot = bot,
				channelId = channelId,
				personId = personId,
				photoId = photoId,
				onIntent = onIntent,
				modifier = Modifier.weight(1f),
			)

			if (call) {
				BarIcon(
					R.drawable.ic_phone,
					size = 22,
					onClick = { onIntent(ConversationIntent.StartCall) },
				)
			}
		}

		if (!pinned.isNullOrBlank()) {
			PinnedLine(
				text = pinned,
				index = pinnedIndex,
				count = pinnedCount,
				onClick = onPinnedClick,
			)
		}
	}
}

@Composable
private fun PeerHeading(
	title: String,
	note: String,
	bot: Boolean,
	channelId: String?,
	personId: String,
	photoId: String,
	onIntent: (ConversationIntent) -> Unit,
	modifier: Modifier,
) {
	Row(
		modifier = modifier
			.clickable(enabled = personId.isNotEmpty() || !bot) { onIntent(ConversationIntent.OpenPerson) },
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		PeerMark(title = title, bot = bot, channelId = channelId, photoId = photoId)
		Column(modifier = Modifier.weight(1f)) {
			Text(
				text = title,
				style = MeridianType.bodyName,
				color = palette.textPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
			if (note.isNotEmpty()) {
				Text(
					text = note,
					style = MeridianType.captionSmall,
					color = palette.textSecondary,
					maxLines = 1,
				)
			}
		}
	}
}

@Composable
internal fun PinnedLine(
	text: String,
	index: Int = 1,
	count: Int = 1,
	onClick: () -> Unit = {},
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.bar.copy(alpha = 0.82f))
			.clickable(onClick = onClick)
			.padding(start = 12.dp, end = 10.dp, top = 6.dp, bottom = 10.dp),
		horizontalArrangement = Arrangement.spacedBy(10.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		PinnedAccent(count = count)

		PinnedWords(
			text = text,
			index = index,
			count = count,
			modifier = Modifier.weight(1f),
		)

		Image(
			painter = painterResource(R.drawable.ic_pinned_list),
			contentDescription = stringResource(R.string.conversation_pin),
			modifier = Modifier.size(20.dp),
			colorFilter = ColorFilter.tint(palette.accentPrimary),
		)
	}
}

@Composable
private fun PinnedAccent(count: Int) {
	if (count > 1) {
		Column(
			modifier = Modifier
				.width(3.dp)
				.height(34.dp),
			verticalArrangement = Arrangement.spacedBy(2.dp),
		) {
			Box(
				modifier = Modifier
					.weight(1f)
					.fillMaxWidth()
					.clip(RoundedCornerShape(2.dp))
					.background(palette.accentPrimary.copy(alpha = 0.35f)),
			)

			Box(
				modifier = Modifier
					.weight(1f)
					.fillMaxWidth()
					.clip(RoundedCornerShape(2.dp))
					.background(palette.accentPrimary),
			)
		}

		return
	}

	Box(
		modifier = Modifier
			.width(3.dp)
			.height(34.dp)
			.clip(RoundedCornerShape(2.dp))
			.background(palette.accentPrimary),
	)
}

@Composable
private fun PinnedWords(
	text: String,
	index: Int,
	count: Int,
	modifier: Modifier = Modifier,
) {
	Column(
		modifier = modifier,
		verticalArrangement = Arrangement.spacedBy(2.dp),
	) {
		Row(
			horizontalArrangement = Arrangement.spacedBy(6.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			Text(
				text = stringResource(R.string.conversation_pinned),
				style = MeridianType.captionDefault.copy(fontWeight = FontWeight.SemiBold),
				color = palette.accentPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
				modifier = Modifier.weight(1f, fill = false),
			)

			if (count > 1) {
				Text(
					text = stringResource(R.string.conversation_pinned_index, index, count),
					style = MeridianType.captionDefault.copy(fontWeight = FontWeight.SemiBold),
					color = palette.accentPrimary,
					maxLines = 1,
				)
			}
		}
		Text(
			text = text,
			style = MeridianType.captionDefault,
			color = palette.textPrimary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
		)
	}
}

@Composable
internal fun EditBar(text: String, onIntent: (ConversationIntent) -> Unit) {
	val border = palette.borderDefault

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.bar)
			.drawBehind {
				val stroke = 1.dp.toPx()

				drawLine(
					border,
					Offset.Zero,
					Offset(size.width, 0f),
					stroke,
				)
			}
			.padding(
				start = 14.dp,
				end = 10.dp,
				top = 8.dp,
				bottom = 8.dp
			),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		BarIcon(R.drawable.ic_edit, size = 22, onClick = null)

		Column(modifier = Modifier.weight(1f)) {
			Text(
				text = stringResource(R.string.conversation_edit),
				style = MeridianType.captionSmall,
				color = palette.accentPrimary
			)

			Text(
				text = text,
				style = MeridianType.captionDefault,
				color = palette.textSecondary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
		}

		BarIcon(UiR.drawable.ic_close, size = 22) {
			onIntent(ConversationIntent.CancelEdit)
		}
	}
}

@Composable
internal fun ReplyBar(author: String, text: String, onIntent: (ConversationIntent) -> Unit) {
	val border = palette.borderDefault

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.bar)
			.drawBehind {
				val stroke = 1.dp.toPx()

				drawLine(
					border,
					Offset.Zero,
					Offset(size.width, 0f),
					stroke,
				)
			}
			.padding(
				start = 14.dp,
				end = 10.dp,
				top = 8.dp,
				bottom = 8.dp
			),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Image(
			painter = painterResource(UiR.drawable.ic_message_reply),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.accentPrimary),
			modifier = Modifier.size(22.dp),
		)

		Column(modifier = Modifier.weight(1f)) {
			Text(
				text = stringResource(R.string.conversation_reply_author, shortName(author)),
				style = MeridianType.captionDefault,
				color = palette.accentPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)

			Text(
				text = if (text.voiceName()) stringResource(VoiceR.string.voice_message) else text,
				style = MeridianType.bodySmall,
				color = palette.textSecondary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
		}

		BarIcon(UiR.drawable.ic_close, size = 12) {
			onIntent(ConversationIntent.CancelReply)
		}
	}
}

@Composable
internal fun ForwardBar(
	from: String,
	content: ForwardContent,
	onIntent: (ConversationIntent) -> Unit,
) {
	val border = palette.borderDefault
	val title = when (content) {
		is ForwardContent.Many -> stringResource(R.string.conversation_forward_many, content.count)
		is ForwardContent.Photo -> stringResource(R.string.conversation_forward_photo)
		is ForwardContent.File -> stringResource(R.string.conversation_forward_file)
		is ForwardContent.Text -> content.value
		is ForwardContent.None -> return
	}

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.bar)
			.drawBehind {
				val stroke = 1.dp.toPx()
				drawLine(border, Offset.Zero, Offset(size.width, 0f), stroke)
			}
			.padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Image(
			painter = painterResource(R.drawable.ic_message_forward),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.accentPrimary),
			modifier = Modifier.size(22.dp),
		)

		Column(modifier = Modifier.weight(1f)) {
			Text(
				text = title,
				style = MeridianType.captionDefault,
				color = palette.accentPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)

			Text(
				text = stringResource(R.string.conversation_forward_from, from),
				style = MeridianType.bodySmall,
				color = palette.textSecondary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
		}

		BarIcon(UiR.drawable.ic_close, size = 12) {
			onIntent(ConversationIntent.CancelForward)
		}
	}
}

private fun shortName(author: String): String {
	val parts = author.trim().split(" ").filter { it.isNotEmpty() }

	return if (parts.size > 2) {
		parts[0] + " " + parts[1]
	} else {
		author
	}
}

@Composable
private fun PeerMark(title: String, bot: Boolean, channelId: String?, photoId: String) {
	if (channelId != null) {
		CatalogAvatar(
			chatId = channelId,
			size = 40.dp,
			style = MeridianType.captionDefault,
		)

		return
	}

	if (!bot) {
		PhotoFace(
			name = title,
			photoId = photoId,
			size = 40.dp,
			corner = 14.dp,
			style = MeridianType.captionDefault,
		)

		return
	}

	val shape = if (bot) CircleShape else RoundedCornerShape(14.dp)

	Box(
		modifier = Modifier
			.size(40.dp)
			.clip(shape)
			.background(markColor(title)),
		contentAlignment = Alignment.Center,
	) {
		Text(
			text = initials(title),
			style = MeridianType.captionDefault,
			color = palette.textOnAccent
		)
	}
}

@Composable
private fun BarIcon(icon: Int, size: Int, onClick: (() -> Unit)?) {
	val modifier = Modifier.size(size.dp)

	Image(
		painter = painterResource(icon),
		contentDescription = null,
		colorFilter = ColorFilter.tint(palette.textPrimary),
		modifier = if (onClick == null) modifier else modifier.clickable(onClick = onClick),
	)
}
