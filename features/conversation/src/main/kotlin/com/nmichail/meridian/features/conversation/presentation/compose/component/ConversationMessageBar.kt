package com.nmichail.meridian.features.conversation.presentation.compose.component

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imeAnimationTarget
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.emoji.emojiCluster
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.features.conversation.presentation.ConversationIntent
import com.nmichail.meridian.features.conversation.presentation.compose.attach.PhotoPreviews
import com.nmichail.meridian.features.conversation.presentation.compose.message.FileMark
import com.nmichail.meridian.shared.voice.presentation.compose.RecordBar
import com.nmichail.meridian.shared.voice.presentation.compose.VoiceButton
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

@Suppress("LongMethod", "CyclomaticComplexMethod", "MagicNumber")
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MessageBar(
	draft: String,
	onIntent: (ConversationIntent) -> Unit,
	fileName: String = "",
	previews: List<ByteArray> = emptyList(),
	placeholder: Int = R.string.conversation_message,
	replyKey: String = "",
	forwarding: Boolean = false,
	modifier: Modifier = Modifier,
) {
	val focus = remember { FocusRequester() }
	val focusManager = LocalFocusManager.current
	val keyboard = LocalSoftwareKeyboardController.current
	val density = LocalDensity.current
	var open by remember { mutableStateOf(false) }
	var holding by remember { mutableStateOf(false) }
	var picking by remember { mutableStateOf(false) }
	var lastImePx by remember { mutableIntStateOf(0) }
	val ime = WindowInsets.ime
	val imeTarget = WindowInsets.imeAnimationTarget
	val imePx = ime.getBottom(density)
	val emojiHeightPx = lastImePx.takeIf { height -> height > 0 } ?: with(density) { 280.dp.roundToPx() }
	val emojiVisible = open || holding
	val reservedHeightPx by animateIntAsState(
		targetValue = if (emojiVisible) emojiHeightPx else 0,
		animationSpec = if (emojiVisible) snap() else spring(),
	)
	val visibleHeightPx = (reservedHeightPx - imePx).coerceAtLeast(0)

	BackHandler(enabled = open) { open = false }
	FocusReply(replyKey = replyKey, focus = focus)

	LaunchedEffect(imeTarget, density) {
		snapshotFlow { imeTarget.getBottom(density) }.collect { height ->
			if (height > 0) {
				lastImePx = height
			}
		}
	}

	LaunchedEffect(holding, ime, imeTarget, density) {
		if (holding) {
			withTimeoutOrNull(1_000L) {
				snapshotFlow {
					val target = imeTarget.getBottom(density)
					target > 0 && ime.getBottom(density) >= target
				}.first { ready -> ready }
			}
			holding = false
		}
	}

	LaunchedEffect(picking) {
		if (picking) {
			open = false
			holding = false
			focusManager.clearFocus(force = true)
			keyboard?.hide()
		}
	}

	Column(modifier = modifier
		.fillMaxWidth()
		.then(if (picking) Modifier.height(0.dp) else Modifier)) {
		if (previews.isNotEmpty()) {
			PhotoPreviews(previews = previews, onClear = { onIntent(ConversationIntent.ClearFile) })
		} else if (fileName.isNotEmpty()) {
			FileChip(
				name = fileName,
				type = "",
				onClear = { onIntent(ConversationIntent.ClearFile) },
			)
		}

		BarRow(
			draft = draft,
			fileName = fileName,
			previews = previews,
			placeholder = placeholder,
			focus = focus,
			picking = picking,
			inset = visibleHeightPx == 0,
			forwarding = forwarding,
			onIntent = onIntent,
			onToggleEmoji = {
				if (open) {
					holding = true
					open = false
					focus.requestFocus()
					keyboard?.show()
				} else {
					holding = false
					open = true
					focusManager.clearFocus(force = true)
					keyboard?.hide()
				}
			},
			onFieldFocus = {
				if (open) {
					holding = true
					open = false
				}
			},
			onPicking = { picking = it },
		)

		if (emojiVisible || reservedHeightPx > 0) {
			Box(
				modifier = Modifier
					.height(with(density) { visibleHeightPx.toDp() })
					.clipToBounds(),
			) {
				EmojiPanel(
					heightPx = emojiHeightPx,
					onEmoji = { emoji -> onIntent(ConversationIntent.ChangeDraft(draft = draft + emoji)) },
					modifier = Modifier.wrapContentHeight(Alignment.Top, unbounded = true),
				)
			}
		}
	}
}

@Composable
private fun BarRow(
	draft: String,
	fileName: String,
	previews: List<ByteArray>,
	placeholder: Int,
	focus: FocusRequester,
	picking: Boolean,
	inset: Boolean,
	forwarding: Boolean,
	onIntent: (ConversationIntent) -> Unit,
	onToggleEmoji: () -> Unit,
	onFieldFocus: () -> Unit,
	onPicking: (Boolean) -> Unit,
) {
	val border = palette.borderDefault
	var recording by remember { mutableStateOf(false) }
	var level by remember { mutableFloatStateOf(0f) }
	var cancel by remember { mutableIntStateOf(0) }

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.bar)
			.then(if (inset) Modifier.navigationBarsPadding() else Modifier)
			.drawBehind {
				drawLine(
					color = border,
					start = Offset.Zero,
					end = Offset(size.width, 0f),
					strokeWidth = 1.dp.toPx(),
				)
			}
			.padding(horizontal = 14.dp, vertical = 8.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		if (recording) {
			RecordBar(
				level = level,
				modifier = Modifier.weight(1f),
				onCancel = { cancel += 1 },
			)
		} else {
			AttachButton(onIntent = onIntent, onPicking = onPicking)

			MessageField(
				draft = draft,
				placeholder = placeholder,
				focus = focus,
				picking = picking,
				onIntent = onIntent,
				onToggleEmoji = onToggleEmoji,
				onFieldFocus = onFieldFocus,
				modifier = Modifier.weight(1f),
			)
		}

		ComposerVoice(
			voice = draft.isEmpty() && fileName.isEmpty() && previews.isEmpty() && !forwarding,
			recording = recording,
			cancel = cancel,
			onRecording = { recording = it },
			onLevel = { level = it },
			onIntent = onIntent,
		)
	}
}

@Composable
private fun MessageField(
	draft: String,
	placeholder: Int,
	focus: FocusRequester,
	picking: Boolean,
	onIntent: (ConversationIntent) -> Unit,
	onToggleEmoji: () -> Unit,
	onFieldFocus: () -> Unit,
	modifier: Modifier = Modifier,
) {
	Row(
		modifier = modifier
			.clip(RoundedCornerShape(20.dp))
			.background(palette.field)
			.padding(
				start = 14.dp,
				end = 12.dp,
				top = 10.dp,
				bottom = 10.dp,
			),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(8.dp),
	) {
		BasicTextField(
			value = draft,
			onValueChange = { onIntent(ConversationIntent.ChangeDraft(draft = it)) },
			textStyle = if (emojiCluster(draft) == 0) {
				MeridianType.chatMessage
			} else {
				MeridianType.chatEmoji
			}.copy(color = palette.textPrimary),
			cursorBrush = SolidColor(palette.accentPrimary),
			modifier = Modifier
				.weight(1f)
				.focusRequester(focus)
				.focusProperties { canFocus = !picking }
				.onFocusChanged { state ->
					if (state.isFocused) {
						onFieldFocus()
					}
				},
			decorationBox = { textField ->
				Box {
					if (draft.isEmpty()) {
						Text(
							text = stringResource(placeholder),
							style = MeridianType.bodyRegular,
							color = palette.textSecondary,
						)
					}

					textField()
				}
			},
		)

		EmojiButton(onToggleEmoji = onToggleEmoji)
	}
}

@Composable
private fun ComposerVoice(
	voice: Boolean,
	recording: Boolean,
	cancel: Int,
	onRecording: (Boolean) -> Unit,
	onLevel: (Float) -> Unit,
	onIntent: (ConversationIntent) -> Unit,
) {
	VoiceButton(
		voice = voice,
		recording = recording,
		onRecording = onRecording,
		onLevel = onLevel,
		onVoice = { bytes, length ->
			onIntent(
				ConversationIntent.AttachFile(
					name = "voice-$length.m4a",
					type = "audio/mp4",
					bytes = bytes,
					document = true,
				),
			)
			onIntent(ConversationIntent.Send)
		},
		onSend = {
			onIntent(ConversationIntent.Send)
		},
		cancel = cancel,
	)
}

@Composable
private fun FocusReply(replyKey: String, focus: FocusRequester) {
	val keyboard = LocalSoftwareKeyboardController.current

	LaunchedEffect(replyKey) {
		if (replyKey.isNotEmpty()) {
			focus.requestFocus()
			keyboard?.show()
		}
	}
}

@Composable
private fun EmojiButton(onToggleEmoji: () -> Unit) {
	Image(
		painter = painterResource(R.drawable.ic_smile),
		contentDescription = stringResource(R.string.conversation_emoji),
		modifier = Modifier
			.size(22.dp)
			.clickable(onClick = onToggleEmoji),
	)
}

@Composable
private fun AttachButton(onIntent: (ConversationIntent) -> Unit, onPicking: (Boolean) -> Unit) {
	var sheet by remember { mutableStateOf(false) }
	val focusManager = LocalFocusManager.current
	val keyboard = LocalSoftwareKeyboardController.current

	if (sheet) {
		AttachMenu(
			onIntent = onIntent,
			onClose = {
				sheet = false
				onPicking(false)
			},
			onPoll = { onIntent(ConversationIntent.ComposePoll) },
		)
	}

	Image(
		painter = painterResource(R.drawable.ic_attach),
		contentDescription = stringResource(R.string.conversation_attach),
		modifier = Modifier
			.size(24.dp)
			.clickable {
				focusManager.clearFocus(force = true)
				keyboard?.hide()
				onPicking(true)
				sheet = true
			},
	)
}

@Composable
private fun FileChip(name: String, type: String, onClear: () -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.bar)
			.padding(start = 14.dp, end = 14.dp, top = 8.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		FileMark(name = name, type = type, size = 36.dp)

		Text(
			text = name,
			style = MeridianType.chatMeta,
			color = palette.textPrimary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)

		Text(
			text = stringResource(R.string.conversation_file_remove),
			style = MeridianType.chatMeta,
			color = palette.accentPrimary,
			modifier = Modifier.clickable(onClick = onClear),
		)
	}
}
