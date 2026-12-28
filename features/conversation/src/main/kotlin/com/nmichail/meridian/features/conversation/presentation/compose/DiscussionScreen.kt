@file:Suppress("TooManyFunctions")

package com.nmichail.meridian.features.conversation.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.features.conversation.presentation.ConversationIntent
import com.nmichail.meridian.features.conversation.presentation.ConversationState
import com.nmichail.meridian.features.conversation.presentation.compose.message.MessageReactions
import com.nmichail.meridian.features.conversation.presentation.compose.message.MessageWords
import com.nmichail.meridian.features.conversation.presentation.compose.poll.LocalPollVotes
import com.nmichail.meridian.shared.voice.presentation.compose.LocalVoiceReading
import com.nmichail.meridian.shared.voice.presentation.compose.LocalVoiceText
import com.nmichail.meridian.features.conversation.presentation.compose.message.MessageRow
import com.nmichail.meridian.features.conversation.presentation.compose.poll.PollCard
import com.nmichail.meridian.features.conversation.presentation.compose.message.quotedScroll
import com.nmichail.meridian.features.conversation.presentation.PollVotes
import com.nmichail.meridian.features.conversation.presentation.compose.message.SelectionBar
import com.nmichail.meridian.features.conversation.presentation.compose.component.PinnedLine
import com.nmichail.meridian.features.conversation.presentation.compose.component.messageClock
import com.nmichail.meridian.features.conversation.presentation.compose.component.messageDay
import com.nmichail.meridian.features.conversation.presentation.compose.message.pressMessage
import com.nmichail.meridian.features.conversation.presentation.file.photoOnly
import com.nmichail.meridian.features.conversation.presentation.file.photoWithText
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.domain.entity.ChatReaction
import com.nmichail.meridian.shared.chat.domain.entity.ChatType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun ColumnScope.DiscussionColumn(
	state: ConversationState.Content,
	focusedMessageId: String?,
	onReactions: (String) -> Unit,
	onIntent: (ConversationIntent) -> Unit,
) {
	val lines = state.lines
	val selectedId = state.selectedId
	val rootId = state.rootId
	val comments = lines.filter { line -> line.id != rootId && line.threadRoot == rootId }
	val root = lines.firstOrNull { line -> line.id == rootId }
	val pinnedIds = alivePins(state.pinnedId, lines)
	var focusLineId by remember { mutableStateOf<String?>(null) }
	var pinIndex by remember(pinnedIds) { mutableIntStateOf(0) }
	var flashId by remember { mutableStateOf<String?>(null) }
	LaunchedEffect(focusedMessageId) {
		flashId = focusedMessageId
		if (focusedMessageId == null) return@LaunchedEffect
		delay(FOCUS_FLASH_MS)
		flashId = null
	}
	val highlightId = focusLineId ?: flashId
	val activePin = pinnedIds.activeAt(pinIndex)

	DiscussionTop(
		state = state,
		lines = lines,
		selectedId = selectedId,
		pinnedIds = pinnedIds,
		activePin = activePin,
		onIntent = onIntent,
		onPinnedClick = {
			activePin?.let { id -> focusLineId = id }
			pinIndex = pinnedIds.nextIndex(activePin)
		},
	)

	CommentList(
		chatId = state.chatId,
		channel = state.type == ChatType.CHANNEL,
		voiceText = state.voiceText,
		voiceReading = state.voiceReading,
		root = root,
		title = state.title,
		lines = lines,
		comments = comments,
		pollVotes = state.pollVotes,
		focusedMessageId = highlightId,
		focusLineId = focusLineId,
		selectedId = selectedId,
		reactions = state.reactions,
		reactionViewers = state.reactionViewers,
		corporate = state.corporate,
		selfName = state.selfName,
		onReactions = onReactions,
		onIntent = onIntent,
		modifier = Modifier.weight(1f),
	)

	MessageInput(
		uiState = state,
		onIntent = onIntent,
		placeholder = R.string.conversation_comment,
	)
}

@Composable
private fun DiscussionTop(
	state: ConversationState.Content,
	lines: List<ChatLine>,
	selectedId: Set<String>,
	pinnedIds: List<String>,
	activePin: String?,
	onIntent: (ConversationIntent) -> Unit,
	onPinnedClick: () -> Unit,
) {
	if (selectedId.isEmpty()) {
		val pinned = lines.firstOrNull { line -> line.id == activePin }

		DiscussionBar(
			title = state.title,
			chatId = state.chatId,
			channel = state.type == ChatType.CHANNEL,
			pinned = pinnedText(pinned),
			pinnedIndex = pinnedIds.pinIndex(activePin),
			pinnedCount = pinnedIds.size.coerceAtLeast(1),
			personId = state.personId,
			photoId = state.barPhoto,
			onIntent = onIntent,
			onPinnedClick = onPinnedClick,
		)

		return
	}

	SelectionBar(
		lines = lines.filter { line -> line.id in selectedId },
		pinnedId = state.pinnedId,
		onIntent = onIntent,
	)
}

@Suppress("LongMethod")
@Composable
private fun DiscussionBar(
	title: String,
	chatId: String,
	channel: Boolean,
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
				drawLine(border, Offset(0f, size.height), Offset(size.width, size.height), stroke)
			},
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.background(palette.bar)
				.padding(start = 10.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(12.dp),
		) {
			Box(
				modifier = Modifier
					.size(28.dp)
					.clip(CircleShape)
					.clickable {
						onIntent(ConversationIntent.NavigateBack)
					},
				contentAlignment = Alignment.Center,
			) {
				Image(
					painter = painterResource(UiR.drawable.ic_back),
					contentDescription = null,
					colorFilter = ColorFilter.tint(palette.textPrimary),
					modifier = Modifier.size(16.dp),
				)
			}

			if (channel) {
				CatalogAvatar(
					chatId = chatId,
					size = 40.dp,
					style = MeridianType.captionDefault,
				)
			} else {
				PhotoFace(
					name = title,
					photoId = photoId,
					size = 40.dp,
					corner = 14.dp,
					style = MeridianType.captionDefault,
				)
			}

			Column(
				modifier = Modifier
					.weight(1f)
					.clickable(enabled = personId.isNotEmpty()) { onIntent(ConversationIntent.OpenPerson) },
				verticalArrangement = Arrangement.spacedBy(2.dp),
			) {
				Text(
					text = title,
					style = MeridianType.bodyName,
					color = palette.textPrimary,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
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
private fun CommentList(
	chatId: String,
	channel: Boolean,
	voiceText: Map<String, String>,
	voiceReading: Set<String>,
	root: ChatLine?,
	title: String,
	lines: List<ChatLine>,
	comments: List<ChatLine>,
	pollVotes: Map<String, PollVotes>,
	focusedMessageId: String?,
	focusLineId: String?,
	selectedId: Set<String>,
	reactions: Map<String, Set<String>>,
	reactionViewers: Map<String, List<ChatReaction>>,
	corporate: Boolean,
	selfName: String,
	onReactions: (String) -> Unit,
	onIntent: (ConversationIntent) -> Unit,
	modifier: Modifier,
) {
	val listState = rememberLazyListState()
	val scope = rememberCoroutineScope()
	val you = stringResource(R.string.conversation_you)
	val greeting = stringResource(R.string.conversation_greeting)
	val messages = comments.filter { line -> line.vote == null && line.end == null }
	FollowComments(listState, messages, root, focusedMessageId)
	ScrollToPinnedComment(listState, focusLineId, messages, root)

	CompositionLocalProvider(LocalPollVotes provides pollVotes, LocalVoiceText provides voiceText, LocalVoiceReading provides voiceReading) {
		LazyColumn(
			state = listState,
			modifier = modifier.fillMaxWidth(),
			contentPadding = PaddingValues(vertical = 10.dp),
			verticalArrangement = Arrangement.spacedBy(6.dp),
		) {
			if (root != null) {
				discussionHeader(
					chatId = chatId,
					channel = channel,
					root = root,
					title = title,
					count = comments.size,
					viewers = reactionViewers[root.id].orEmpty(),
					selfName = selfName,
					onIntent = onIntent,
				)
			}

			items(messages, key = { line -> line.id }) { line ->
				MessageRow(
					chatId = chatId,
					channel = channel,
					line = line,
					continued = false,
					selected = line.id in selectedId,
					focused = line.id == focusedMessageId,
					reactions = reactions[line.id].orEmpty(),
					viewers = reactionViewers[line.id].orEmpty(),
					corporate = corporate,
					comments = 0,
					onReactions = if (reactionViewers[line.id].orEmpty().isEmpty()) {
						null
					} else {
						{ onReactions(line.id) }
					},
					onQuote = quotedScroll(
						lines = comments + listOfNotNull(root),
						visible = messages,
						offset = if (root != null) 2 else 0,
						you = you,
						greeting = greeting,
					) { index ->
						scope.launch { listState.animateScrollToItem(index) }
					},
					onIntent = onIntent,
				)
			}
		}
	}
}

private fun LazyListScope.discussionHeader(
	chatId: String,
	channel: Boolean,
	root: ChatLine,
	title: String,
	count: Int,
	viewers: List<ChatReaction>,
	selfName: String,
	onIntent: (ConversationIntent) -> Unit,
) {
	item(key = "post") {
		DiscussionPost(
			chatId = chatId,
			channel = channel,
			line = root,
			title = title,
			count = count,
			viewers = viewers,
			selfName = selfName,
			onIntent = onIntent,
		)
	}
	item(key = "pill") {
		CommentPill(count = count)
	}
}

@Composable
private fun DiscussionPost(
	chatId: String,
	channel: Boolean,
	line: ChatLine,
	title: String,
	count: Int,
	viewers: List<ChatReaction>,
	selfName: String,
	onIntent: (ConversationIntent) -> Unit,
) {
	val author = line.author

	val name = if (!author.isNullOrBlank()) {
		author
	} else if (line.mine) {
		selfName
	} else {
		title
	}

	val poll = !line.deleted && line.poll != null

	Column(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 10.dp)
			.clip(RoundedCornerShape(18.dp))
			.background(palette.surface)
			.then(if (poll) Modifier else Modifier.pressMessage(line.id, onIntent))
			.padding(12.dp),
		verticalArrangement = Arrangement.spacedBy(8.dp),
	) {
		PostAuthor(
			chatId = chatId,
			channel = channel,
			name = name,
			photoId = line.authorPhoto,
			sentAt = line.sentAt,
			modifier = if (poll) Modifier.pressMessage(line.id, onIntent) else Modifier,
		)

		PostBody(line = line, onIntent = onIntent)

		if (viewers.isNotEmpty()) {
			MessageReactions(
				viewers = viewers,
				reactions = emptySet(),
				mine = false,
				onReactions = null,
			)
		}

		PostMeta(count = count)
	}
}

@Composable
private fun PostBody(line: ChatLine, onIntent: (ConversationIntent) -> Unit) {
	val text = if (line.id == "hello") stringResource(R.string.conversation_greeting) else line.text
	val poll = if (line.deleted) null else line.poll
	val votes = LocalPollVotes.current[line.id]
	val photo = line.photoOnly() || line.photoWithText()
	val withText = text.isNotEmpty() && text != line.fileName

	if (poll != null) {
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
		return
	}

	MessageWords(
		line = line,
		text = text,
		photo = photo,
		withText = withText,
		color = palette.textPrimary,
		reserve = 0.dp,
		mine = false,
		onOpen = {
			onIntent(
				ConversationIntent.OpenFile(
					fileId = line.fileId,
					fileName = line.fileName,
					fileType = line.fileType,
				),
			)
		},
		onIntent = onIntent,
	)
}

@Composable
private fun PostAuthor(
	chatId: String,
	channel: Boolean,
	name: String,
	photoId: String,
	sentAt: String?,
	modifier: Modifier = Modifier,
) {
	Row(
		modifier = modifier.fillMaxWidth(),
		horizontalArrangement = Arrangement.spacedBy(10.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		if (name.isBlank()) {
			Box(
				modifier = Modifier
					.size(36.dp)
					.clip(CircleShape)
					.background(palette.field),
				contentAlignment = Alignment.Center,
			) {
				Image(
					painter = painterResource(UiR.drawable.ic_tab_profile),
					contentDescription = null,
					colorFilter = ColorFilter.tint(palette.textSecondary),
					modifier = Modifier.size(20.dp),
				)
			}
		} else if (channel) {
			CatalogAvatar(
				chatId = chatId,
				size = 36.dp,
				style = MeridianType.captionDefault.copy(fontWeight = FontWeight.SemiBold),
			)
		} else {
			PhotoFace(
				name = name,
				photoId = photoId,
				size = 36.dp,
				style = MeridianType.captionDefault.copy(fontWeight = FontWeight.SemiBold),
			)
		}

		Column {
			Text(
				text = name,
				style = MeridianType.bodyName,
				color = palette.textPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)

			Text(
				text = postedAt(sentAt),
				style = MeridianType.captionSmall,
				color = palette.textSecondary,
				maxLines = 1,
			)
		}
	}
}

@Composable
private fun PostMeta(count: Int) {
	Row(
		modifier = Modifier.fillMaxWidth(),
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Spacer(modifier = Modifier.weight(1f))

		Image(
			painter = painterResource(R.drawable.ic_message_forum),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textSecondary),
			modifier = Modifier.size(16.dp),
		)

		Text(
			text = count.toString(),
			style = MeridianType.captionSmall,
			color = palette.textSecondary,
		)
	}
}

@Composable
private fun CommentPill(count: Int) {
	Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
		Text(
			text = stringResource(R.string.conversation_comments, count),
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
private fun postedAt(iso: String?): String {
	val day = messageDay(iso)
	val clock = messageClock(iso)

	if (day.isNullOrBlank()) {
		return clock
	}

	return "$day, $clock"
}