package com.nmichail.meridian.features.conversation.presentation.compose.message

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.nmichail.meridian.component.ui.emoji.emojiCluster
import com.nmichail.meridian.component.ui.text.MUiLinkedText
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.SelectedTheme
import com.nmichail.meridian.component.ui.theme.palette

@Composable
internal fun SpokenText(
	text: String,
	color: Color,
	mine: Boolean,
	onLink: (String) -> Unit = {},
) {
	val style = if (emojiCluster(text) == 0) {
		MeridianType.chatMessage
	} else {
		MeridianType.chatEmoji
	}

	val mark = bubbleMark(mine)
	val link = if (mine || !SelectedTheme.isDarkTheme()) mark else Color.White

	MUiLinkedText(
		text = text,
		style = style,
		textColor = color,
		linkColor = link,
		mentionColor = mark,
		onLinkClick = onLink,
	)
}

@Composable
internal fun bubbleMark(mine: Boolean): Color =
	if (mine && SelectedTheme.isDarkTheme()) Color(color = 0xFFFFE7A3) else palette.accentPrimary