@file:Suppress("TooManyFunctions")

package com.nmichail.meridian.features.conversation.presentation.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LiveData
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.photo.PhotoViewer
import com.nmichail.meridian.component.ui.effect.LiveDataEffect
import com.nmichail.meridian.component.ui.snackbar.MUiSnackbarHost
import com.nmichail.meridian.component.ui.snackbar.showErrorSnackBar
import com.nmichail.meridian.component.ui.status.statusNote
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.core.network.R as NetworkR
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.features.conversation.presentation.ConversationEvent
import com.nmichail.meridian.shared.chat.presentation.asFile
import com.nmichail.meridian.shared.chat.presentation.mediaType
import com.nmichail.meridian.features.conversation.presentation.ConversationIntent
import com.nmichail.meridian.features.conversation.presentation.ConversationState
import com.nmichail.meridian.features.conversation.presentation.ForwardContent
import com.nmichail.meridian.component.ui.emoji.MessageReaction
import com.nmichail.meridian.features.conversation.presentation.compose.attach.ChatGallery
import com.nmichail.meridian.features.conversation.presentation.compose.component.DayLine
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.features.conversation.presentation.compose.component.ConversationBar
import com.nmichail.meridian.features.conversation.presentation.compose.message.DayPill
import com.nmichail.meridian.features.conversation.presentation.compose.poll.LocalPollVotes
import com.nmichail.meridian.shared.voice.presentation.compose.LocalVoiceReading
import com.nmichail.meridian.shared.voice.presentation.compose.LocalVoiceText
import com.nmichail.meridian.features.conversation.presentation.compose.poll.OpenPoll
import com.nmichail.meridian.features.conversation.presentation.compose.poll.PollVoteSheet
import com.nmichail.meridian.features.conversation.presentation.PollVotes
import com.nmichail.meridian.features.conversation.presentation.compose.component.EditBar
import com.nmichail.meridian.features.conversation.presentation.compose.component.MentionList
import com.nmichail.meridian.features.conversation.presentation.compose.component.MessageBar
import com.nmichail.meridian.component.playback.MediaPlayback
import com.nmichail.meridian.features.conversation.presentation.compose.message.MessageMenuHost
import com.nmichail.meridian.features.conversation.presentation.compose.message.MessageRow
import com.nmichail.meridian.features.conversation.presentation.compose.message.quoteIndex
import com.nmichail.meridian.features.conversation.presentation.compose.message.quotedId
import com.nmichail.meridian.features.conversation.presentation.compose.message.ReactionSheet
import com.nmichail.meridian.features.conversation.presentation.compose.component.ForwardBar
import com.nmichail.meridian.features.conversation.presentation.compose.component.ReplyBar
import com.nmichail.meridian.features.conversation.presentation.compose.message.SelectionBar
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.domain.entity.ChatReaction
import com.nmichail.meridian.shared.chat.domain.entity.ChatType

@Composable
fun ConversationScreen(
	chatId: String,
	title: String,
	corporate: Boolean,
	rootId: String?,
	personId: String,
	focusedMessageId: String?,
	state: StateFlow<ConversationState>,
	event: LiveData<ConversationEvent>,
	onIntent: (ConversationIntent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()

	var reactionsLine by remember { mutableStateOf<String?>(null) }

	val snackBarHostState = remember { SnackbarHostState() }

	LaunchedEffect(Unit) {
		onIntent(
			ConversationIntent.LoadInitialData(
				chatId = chatId,
				title = title,
				corporate = corporate,
				rootId = rootId,
				personId = personId,
			),
		)

		onIntent(ConversationIntent.SyncTitles)
	}

	EventObserver(
		event = event,
		snackBarHostState = snackBarHostState,
	)

	Box(
		modifier = Modifier
			.fillMaxSize()
			.chatFoodBackground(),
	) {
		ConversationBody(
			state = uiState,
			title = title,
			chatId = chatId,
			personId = personId,
			focusedMessageId = focusedMessageId,
			reactionsLine = reactionsLine,
			onReactions = { lineId -> reactionsLine = lineId },
			onDismissReactions = { reactionsLine = null },
			onIntent = onIntent,
		)

		MUiSnackbarHost(
			snackBarHostState = snackBarHostState,
			modifier = Modifier
				.align(Alignment.BottomCenter)
				.padding(horizontal = 16.dp, vertical = 24.dp),
		)

		val content = uiState as? ConversationState.Content
		if (content != null) {
			OpenPoll(
				open = content.composePoll,
				onClose = { onIntent(ConversationIntent.DismissComposePoll) },
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun ConversationBody(
	state: ConversationState,
	title: String,
	chatId: String,
	personId: String,
	focusedMessageId: String?,
	reactionsLine: String?,
	onReactions: (String) -> Unit,
	onDismissReactions: () -> Unit,
	onIntent: (ConversationIntent) -> Unit,
) {
	when (state) {
		ConversationState.Initial,
		ConversationState.Loading,
		-> Column(modifier = Modifier.fillMaxSize()) {
			ConversationBar(
				title = title,
				note = "",
				bot = chatId.startsWith(prefix = "bot:"),
				call = false,
				channelId = null,
				pinned = null,
				personId = personId,
				photoId = "",
				onIntent = onIntent,
			)

			Box(modifier = Modifier.weight(1f))
		}

		is ConversationState.Error -> Error(message = state.message)

		is ConversationState.Content -> ConversationReady(
			state = state,
			focusedMessageId = focusedMessageId,
			reactionsLine = reactionsLine,
			onReactions = onReactions,
			onDismissReactions = onDismissReactions,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun ConversationReady(
	state: ConversationState.Content,
	focusedMessageId: String?,
	reactionsLine: String?,
	onReactions: (String) -> Unit,
	onDismissReactions: () -> Unit,
	onIntent: (ConversationIntent) -> Unit,
) {
	Box(modifier = Modifier.fillMaxSize()) {
		Column(modifier = Modifier.fillMaxSize()) {
			ConversationColumn(
				state = state,
				focusedMessageId = focusedMessageId,
				onReactions = onReactions,
				onIntent = onIntent,
			)
		}

		MessageMenuHost(
			lines = state.lines,
			menuLineId = state.menuLineId,
			pinnedId = state.pinnedId,
			reactions = MessageReaction.entries,
			selected = state.reactions[state.menuLineId].orEmpty(),
			onIntent = onIntent,
		)

		ReactionSheet(
			open = reactionsLine != null,
			viewers = state.reactionViewers[reactionsLine].orEmpty(),
			onDismiss = onDismissReactions,
		)

		PollVoteSheet(
			state = state,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun EventObserver(
	event: LiveData<ConversationEvent>,
	snackBarHostState: SnackbarHostState,
) {
	val context = LocalContext.current
	var picture by remember { mutableStateOf<ByteArray?>(null) }

	LiveDataEffect(event) { value ->
		if (value is ConversationEvent.OpenedFile && value.type.mediaType().startsWith("audio/")) {
			MediaPlayback.play(context, value.fileId, value.bytes, value.type.mediaType())
			return@LiveDataEffect
		}

		if (value is ConversationEvent.OpenedFile && value.type.mediaType().startsWith("image/") && !value.type.asFile()) {
			picture = value.bytes

			return@LiveDataEffect
		}

		if (value is ConversationEvent.OpenedFile) {
			launch {
				context.shareFile(name = value.name, type = value.type, bytes = value.bytes)
			}

			return@LiveDataEffect
		}

		if (value is ConversationEvent.CannotCallSelf) {
			showErrorSnackBar(
				snackBarHostState = snackBarHostState,
				message = context.getString(R.string.conversation_call_self),
			)
			return@LiveDataEffect
		}

		if (value is ConversationEvent.NoConnection) {
			showErrorSnackBar(
				snackBarHostState = snackBarHostState,
				message = context.getString(NetworkR.string.error_no_connection),
			)
			return@LiveDataEffect
		}

		showErrorSnackBar(
			snackBarHostState = snackBarHostState,
			title = context.getString(NetworkR.string.error_event_title),
			message = context.getString(value.messageId()),
		)
	}

	val photo = picture

	if (photo != null) {
		PhotoViewer(bytes = photo, onClose = { picture = null })
	}
}

private fun ConversationEvent.messageId(): Int =
	when (this) {
		ConversationEvent.NoConnection -> NetworkR.string.error_no_connection
		ConversationEvent.Error -> NetworkR.string.error_unknown
		ConversationEvent.FileRejected -> R.string.conversation_file_rejected
		ConversationEvent.CannotCallSelf -> R.string.conversation_call_self
		is ConversationEvent.OpenedFile -> NetworkR.string.error_unknown
	}

@Suppress("LongMethod")
@Composable
private fun ColumnScope.ConversationColumn(
	state: ConversationState.Content,
	focusedMessageId: String?,
	onReactions: (String) -> Unit,
	onIntent: (ConversationIntent) -> Unit,
) {
	if (state.photo.isNotEmpty()) {
		ChatGallery(
			lines = state.lines,
			photoId = state.photo,
			onClose = { onIntent(ConversationIntent.NavigateBack) },
			onPlay = { id, name, type ->
				onIntent(ConversationIntent.PlayFile(fileId = id, fileName = name, fileType = type))
			},
		)
	}

	val lines = state.lines
	val selectedId = state.selectedId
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

	if (state.rootId != null) {
		DiscussionColumn(
			state = state,
			focusedMessageId = focusedMessageId,
			onReactions = onReactions,
			onIntent = onIntent,
		)

		return
	}

	ConversationTop(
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

	MessageList(
		chatId = state.chatId,
		channel = state.type == ChatType.CHANNEL,
		voiceText = state.voiceText,
		voiceReading = state.voiceReading,
		days = state.days,
		pollVotes = state.pollVotes,
		focusedMessageId = highlightId,
		focusLineId = focusLineId,
		comments = lines.mapNotNull { line -> line.threadRoot }.groupingBy { root -> root }.eachCount(),
		selectedId = selectedId,
		reactions = state.reactions,
		reactionViewers = state.reactionViewers,
		corporate = state.corporate,
		onReactions = onReactions,
		onIntent = onIntent,
		modifier = Modifier.weight(1f),
	)

	if (state.writable) {
		MessageInput(
			uiState = state,
			onIntent = onIntent,
		)
	}
}

@Composable
internal fun MessageInput(
	uiState: ConversationState.Content,
	onIntent: (ConversationIntent) -> Unit,
	placeholder: Int = R.string.conversation_message,
) {
	if (uiState.mentionQuery != null) {
		MentionList(
			mentions = uiState.mentions,
			everyone = uiState.mentionEveryone,
			members = uiState.members,
			onPick = { token -> onIntent(ConversationIntent.PickMention(token = token)) },
		)
	}

	if (uiState.editingId != null) {
		EditBar(uiState.editingText, onIntent)
	}

	if (uiState.forwardContent !is ForwardContent.None) {
		ForwardBar(
			from = uiState.forwardFrom,
			content = uiState.forwardContent,
			onIntent = onIntent,
		)
	} else if (uiState.replyAuthor.isNotEmpty()) {
		ReplyBar(
			author = uiState.replyName,
			text = uiState.replyText,
			onIntent = onIntent,
		)
	}

	MessageBar(
		draft = uiState.draft,
		fileName = uiState.fileName,
		previews = uiState.previews,
		placeholder = placeholder,
		replyKey = uiState.replyAuthor + uiState.replyText + when (val content = uiState.forwardContent) {
			ForwardContent.None -> ""
			else -> content.toString()
		},
		forwarding = uiState.forwardItems.isNotEmpty(),
		onIntent = onIntent,
	)
}

@Composable
private fun MessageList(
	chatId: String,
	channel: Boolean,
	voiceText: Map<String, String>,
	voiceReading: Set<String>,
	days: Map<String, List<DayLine>>,
	pollVotes: Map<String, PollVotes>,
	focusedMessageId: String?,
	focusLineId: String?,
	comments: Map<String, Int>,
	selectedId: Set<String>,
	reactions: Map<String, Set<String>>,
	reactionViewers: Map<String, List<ChatReaction>>,
	corporate: Boolean,
	onReactions: (String) -> Unit,
	onIntent: (ConversationIntent) -> Unit,
	modifier: Modifier,
) {
	val newest = days.values.lastOrNull()?.lastOrNull()?.line
	val lines = days.values.flatten().map { row -> row.line }
	val listState = rememberLazyListState()
	val scope = rememberCoroutineScope()
	val you = stringResource(R.string.conversation_you)
	val greeting = stringResource(R.string.conversation_greeting)

	FollowMessages(listState, newest, focusedMessageId, focusedMessageId?.let(days::quoteIndex) ?: -1)
	ScrollToPinned(listState, focusLineId, days)

	CompositionLocalProvider(LocalPollVotes provides pollVotes, LocalVoiceText provides voiceText, LocalVoiceReading provides voiceReading) {
	LazyColumn(
		state = listState,
		modifier = modifier.fillMaxWidth(),
		reverseLayout = true,
		contentPadding = PaddingValues(vertical = 10.dp),
		verticalArrangement = Arrangement.spacedBy(6.dp),
	) {
		days.entries.reversed().forEach { (label, dayLines) ->
			items(
				items = dayLines.asReversed().filter { row -> row.line.vote == null && row.line.end == null },
				key = { row -> row.line.id },
			) { row ->
				MessageRow(
					chatId = chatId,
					channel = channel,
					line = row.line,
					continued = row.continued,
					selected = row.line.id in selectedId,
					focused = row.line.id == focusedMessageId,
					reactions = reactions[row.line.id].orEmpty(),
					viewers = reactionViewers[row.line.id].orEmpty(),
					corporate = corporate,
					comments = comments[row.line.id] ?: 0,
					onReactions = if (reactionViewers[row.line.id].orEmpty().isEmpty()) {
						null
					} else {
						{ onReactions(row.line.id) }
					},
					onQuote = { author, text ->
						val id = lines.quotedId(author = author, text = text, you = you, greeting = greeting)
						val index = if (id == null) -1 else days.quoteIndex(id)

						if (index >= 0) {
							scope.launch { listState.animateScrollToItem(index) }
						}
					},
					onIntent = onIntent,
				)
			}

			if (label.isNotEmpty()) {
				item(key = "day-$label") {
					DayPill(label)
				}
			}
		}
	}
	}
}

@Composable
private fun ConversationTop(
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

		ConversationBar(
			title = state.title,
			note = barNote(state),
			bot = state.bot,
			call = !state.bot && state.type != null && state.type != ChatType.CHANNEL,
			channelId = state.chatId.takeIf { state.type == ChatType.CHANNEL },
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

@Composable
private fun barNote(state: ConversationState.Content): String {
	if (state.bot) {
		return stringResource(R.string.conversation_bot)
	}

	if (state.type == ChatType.CHANNEL) {
		return stringResource(R.string.conversation_channel)
	}

	if (state.personId.isEmpty()) {
		if (state.members > 0) {
			return pluralStringResource(R.plurals.conversation_members, state.members, state.members)
		}

		return ""
	}

	return statusNote(
		online = state.statusOnline,
		lastSeenAt = state.statusLastSeen,
		onlineShown = true,
	)
}

@Composable
private fun Error(message: Int) {
	Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		Text(
			text = stringResource(message),
			style = MeridianType.bodyRegular,
			color = palette.statusError,
		)
	}
}