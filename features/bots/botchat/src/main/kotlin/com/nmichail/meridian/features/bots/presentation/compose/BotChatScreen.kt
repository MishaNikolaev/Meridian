package com.nmichail.meridian.features.bots.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LiveData
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.error.MUiErrorInPlace
import com.nmichail.meridian.component.ui.snackbar.MUiSnackbarHost
import com.nmichail.meridian.component.ui.text.MUiLinkedText
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.SelectedTheme
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.bots.R
import com.nmichail.meridian.shared.bots.domain.entity.BotAction
import com.nmichail.meridian.shared.bots.domain.entity.BotMessage
import com.nmichail.meridian.features.bots.presentation.BotChatEvent
import com.nmichail.meridian.features.bots.presentation.BotChatIntent
import com.nmichail.meridian.features.bots.presentation.BotChatState
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import kotlinx.coroutines.flow.StateFlow

@Composable
fun BotChatScreen(
	state: StateFlow<BotChatState>,
	event: LiveData<BotChatEvent>,
	botId: String,
	messageId: String,
	onIntent: (BotChatIntent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()
	val lifecycleOwner = LocalLifecycleOwner.current
	val snackBarHostState = remember { SnackbarHostState() }

	DisposableEffect(lifecycleOwner) {
		val observer = LifecycleEventObserver { _, event ->
			if (event == Lifecycle.Event.ON_RESUME) {
				onIntent(BotChatIntent.Load(botId = botId, messageId = messageId))
			}
		}

		lifecycleOwner.lifecycle.addObserver(observer)

		onDispose {
			lifecycleOwner.lifecycle.removeObserver(observer)
		}
	}

	BotChatEvents(event = event, snackBarHostState = snackBarHostState)

	Box(modifier = Modifier.fillMaxSize()) {
		when (val current = uiState) {
			BotChatState.Initial,
			BotChatState.Loading,
			-> Box(modifier = Modifier.fillMaxSize().background(palette.chatBackground))

			is BotChatState.Error -> Box(
				modifier = Modifier
					.fillMaxSize()
					.background(palette.page),
			) {
				MUiErrorInPlace(
					message = stringResource(current.message),
					retry = stringResource(UiR.string.error_retry),
					back = stringResource(UiR.string.error_back),
					onRetry = { onIntent(BotChatIntent.Load(botId = botId, messageId = messageId)) },
					onBack = { onIntent(BotChatIntent.Back) },
					modifier = Modifier.align(Alignment.Center),
				)
			}

			is BotChatState.Content -> BotChatContent(chat = current, botId = botId, onIntent = onIntent)
		}

		MUiSnackbarHost(
			snackBarHostState = snackBarHostState,
			modifier = Modifier
				.align(Alignment.BottomCenter)
				.padding(horizontal = 16.dp, vertical = 24.dp),
		)
	}
}

@Composable
private fun BotChatContent(
	chat: BotChatState.Content,
	botId: String,
	onIntent: (BotChatIntent) -> Unit,
) {
	val listState = rememberLazyListState()
	LaunchedEffect(chat.messages.size, chat.messageId) {
		val messageIndex = chat.messages.indexOfFirst { it.id == chat.messageId }
		when {
			messageIndex >= 0 -> listState.animateScrollToItem(messageIndex)
			chat.messages.isNotEmpty() -> listState.animateScrollToItem(chat.messages.lastIndex)
		}
	}

	Column(
		modifier = Modifier
			.fillMaxSize()
			.imePadding()
			.navigationBarsPadding(),
	) {
		BotChatHeader(botId = botId, onIntent = onIntent)
		LazyColumn(
			state = listState,
			modifier = Modifier
				.weight(1f)
				.fillMaxWidth()
				.botChatBackground()
				.padding(horizontal = 10.dp, vertical = 8.dp),
			verticalArrangement = Arrangement.spacedBy(6.dp),
		) {
			items(chat.messages, key = { it.id }) { message ->
				BotBubble(message = message, selfId = chat.selfId, onIntent = onIntent)
			}
		}
		BotComposer(chat = chat, onIntent = onIntent)
	}
}

@Composable
private fun BotBubble(
	message: BotMessage,
	selfId: String,
	onIntent: (BotChatIntent) -> Unit,
) {
	Column(
		modifier = Modifier.fillMaxWidth(),
		horizontalAlignment = if (message.mine) Alignment.End else Alignment.Start,
	) {
		Column(
			modifier = Modifier
				.widthIn(max = 304.dp)
				.clip(
					RoundedCornerShape(
						topStart = 16.dp,
						topEnd = 16.dp,
						bottomStart = if (message.mine) 16.dp else 4.dp,
						bottomEnd = if (message.mine) 4.dp else 16.dp,
					),
				)
				.background(if (message.mine) palette.chatOutgoing else palette.chatIncoming),
		) {
			Column(
				modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 8.dp),
				verticalArrangement = Arrangement.spacedBy(4.dp),
			) {
				val ink = if (message.mine) palette.chatOutgoingText else palette.textPrimary

				if (message.title.isNotEmpty()) {
					Text(
						text = message.title.replace(MR_TITLE, "$1 "),
						style = if (message.title == "Справка") {
							MeridianType.bodyDefault.copy(fontWeight = FontWeight.Bold)
						} else {
							MeridianType.bodyDefault
						},
						color = ink,
					)
				}

				if (message.text.isNotEmpty()) {
					BotMessageText(text = message.text, color = ink, selfId = selfId, onIntent = onIntent)
				}
				message.meta.forEach { line ->
					BotMetaLine(line)
				}

				Text(
					text = clock(message.sentAt),
					modifier = Modifier.align(Alignment.End),
					style = MeridianType.captionSmall.copy(fontSize = MeridianType.captionSmall.fontSize),
					color = palette.textSecondary,
				)
			}

			if (!message.mine && message.actions.isNotEmpty()) {
				BotActions(message = message, onIntent = onIntent)
			}
		}
	}
}

@Composable
private fun BotActions(
	message: BotMessage,
	onIntent: (BotChatIntent) -> Unit,
) {
	val line = palette.borderDefault
	Column(modifier = Modifier.fillMaxWidth()) {
		message.actions.forEach { action ->
			BotActionButton(
				message = message,
				action = action,
				line = line,
				onIntent = onIntent,
			)
		}
	}
}

@Suppress("MagicNumber")
@Composable
private fun BotActionButton(
	message: BotMessage,
	action: BotAction,
	line: Color,
	onIntent: (BotChatIntent) -> Unit,
) {
	Box(
		modifier = Modifier
			.fillMaxWidth()
			.drawBehind {
				drawLine(line, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx())
			}
			.background(if (palette.page.luminance() < 0.5f) Color.Black else Color.White)
			.clickable {
				onIntent(BotChatIntent.Action(message.id, action.id, message.url))
			}
			.padding(vertical = 12.dp),
		contentAlignment = Alignment.Center,
	) {
		Text(
			text = action.label,
			style = MeridianType.bodySmall.copy(fontWeight = FontWeight.SemiBold),
			color = if (palette.page.luminance() < 0.5f) Color.White else Color.Black,
		)
	}
}

@Composable
private fun BotMetaLine(line: String) {
	val metaText = botTerm(line.replace(" · +", " +"))
	Text(
		text = buildAnnotatedString {
			var start = 0
			DIFF.findAll(metaText).forEach { match ->
				append(metaText.substring(start, match.range.first))
				withStyle(
					SpanStyle(
						color = if (match.value.startsWith("+")) palette.statusSuccess else palette.statusError,
					),
				) {
					append(match.value)
				}
				start = match.range.last + 1
			}
			append(metaText.substring(start))
		},
		style = MeridianType.bodySmall,
		color = palette.textSecondary,
	)
}

@Composable
private fun BotMessageText(
	text: String,
	color: Color,
	selfId: String,
	onIntent: (BotChatIntent) -> Unit,
) {
	val lines = text.lines()
	val messageText = if (lines.size > 1 && lines[0].startsWith("Слежу за") && lines[1] == "Команды:") {
		lines[0] + "\n\n" + lines.drop(1).joinToString("\n")
	} else {
		text
	}

	if (listOf("http", "meridian.mtc.ru/c/", "@").any(messageText::contains)) {
		MUiLinkedText(
			text = messageText,
			style = MeridianType.bodyRegular,
			modifier = Modifier,
			linkText = null,
			textColor = color,
			linkColor = if (SelectedTheme.isDarkTheme()) Color.White else palette.accentPrimary,
			maxLines = Int.MAX_VALUE,
			overflow = TextOverflow.Clip,
			onTextLayout = null,
			mentionColor = palette.accentPrimary,
			onLinkClick = { url -> onIntent(BotChatIntent.OpenLink(url)) },
			onLinkLongClick = {},
			onMentionClick = { username -> onIntent(BotChatIntent.OpenPerson(username)) },
			selfId = selfId,
		)
		return
	}

	Text(
		text = buildAnnotatedString {
			messageText.lines().forEachIndexed { index, line ->
				if (index > 0) {
					append('\n')
				}
				if (line == "Команды:" || line == "Справка") {
					withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
						append(line)
					}
				} else {
					append(line)
				}
			}
		},
		style = MeridianType.bodyRegular,
		color = color,
	)
}

@Composable
private fun BotComposer(
	chat: BotChatState.Content,
	onIntent: (BotChatIntent) -> Unit,
) {
	val border = palette.borderDefault
	var focused by remember { mutableStateOf(false) }
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.bar)
			.drawBehind {
				val stroke = 1.dp.toPx()
				drawLine(border, Offset(0f, 0f), Offset(size.width, 0f), stroke)
			}
			.padding(horizontal = 14.dp, vertical = 12.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		BasicTextField(
			value = chat.draft,
			onValueChange = { onIntent(BotChatIntent.Draft(it)) },
			modifier = Modifier
				.weight(1f)
				.onFocusChanged { focused = it.isFocused },
			textStyle = MeridianType.chatMessage.copy(color = palette.textPrimary),
			cursorBrush = SolidColor(palette.accentPrimary),
			maxLines = COMPOSER_LINES,
			decorationBox = { inner ->
				Box(
					modifier = Modifier
						.fillMaxWidth()
						.clip(RoundedCornerShape(20.dp))
						.background(palette.field)
						.padding(horizontal = 14.dp, vertical = 10.dp),
				) {
					if (chat.draft.isEmpty() && !focused) {
						Text(
							text = stringResource(R.string.bot_compose),
							style = MeridianType.bodyRegular,
							color = palette.textSecondary,
						)
					}

					inner()
				}
			},
		)
		val send = chat.draft.isNotBlank()
		Image(
			painter = painterResource(R.drawable.ic_send),
			contentDescription = null,
			modifier = Modifier
				.size(18.dp)
				.clickable(enabled = send && !chat.sending) { onIntent(BotChatIntent.Send) },
			colorFilter = ColorFilter.tint(if (send) palette.accentPrimary else palette.textSecondary),
		)
	}
}

@Composable
private fun Modifier.botChatBackground(): Modifier {
	val base = palette.chatBackground
	val ink = ColorFilter.tint(palette.textSecondary.copy(alpha = 0.22f))
	val painter = painterResource(R.drawable.bg_i_like_food)
	return background(base).drawBehind {
		val tile = 130.dp.toPx()
		val columns = (size.width / tile).toInt() + 1
		val rows = (size.height / tile).toInt() + 1
		for (index in 0 until columns * rows) {
			drawContext.canvas.save()
			drawContext.transform.translate((index % columns) * tile, (index / columns) * tile)
			with(painter) {
				draw(size = Size(tile, tile), colorFilter = ink)
			}
			drawContext.canvas.restore()
		}
	}
}

private fun clock(sentAt: String): String {
	return try {
		DateTimeFormatter.ofPattern("HH:mm").format(Instant.parse(sentAt).atZone(ZoneId.systemDefault()))
	} catch (_: DateTimeParseException) {
		""
	}
}

private const val COMPOSER_LINES = 6

private val DIFF = Regex("""(?<![\p{L}\d])[+−-]\d+(?!\d)""")

private val MR_TITLE = Regex("""^(MR !\d+) · """)
