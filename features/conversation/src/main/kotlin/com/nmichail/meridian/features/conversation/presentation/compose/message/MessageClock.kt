package com.nmichail.meridian.features.conversation.presentation.compose.message

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.presentation.compose.component.messageClock
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine
import com.nmichail.meridian.shared.chat.domain.entity.ChatReaction

@Composable
internal fun MessageClock(
	line: ChatLine,
	meta: Color,
	checked: Boolean,
	photo: Boolean,
	withText: Boolean,
	modifier: Modifier,
) {
	val scrim = if (photo && !withText) {
		Modifier
			.clip(RoundedCornerShape(10.dp))
			.background(palette.captionScrim)
			.padding(horizontal = 6.dp, vertical = 2.dp)
	} else {
		Modifier
	}

	Meta(
		time = messageClock(line.sentAt),
		color = if (photo && !withText) Color.White else meta,
		checked = checked,
		edited = line.edited && !line.deleted,
		modifier = modifier.zIndex(1f).then(clockPadding(photo = photo, withText = withText)).then(scrim),
	)
}

private fun clockPadding(photo: Boolean, withText: Boolean): Modifier {
	return when {
		photo && !withText -> Modifier.padding(end = 8.dp, bottom = 8.dp)
		photo -> Modifier.padding(end = 12.dp, bottom = 8.dp)
		else -> Modifier
	}
}

internal fun ChatLine.clockOnText(
	viewers: List<ChatReaction>,
	reactions: Set<String>,
	comments: Int,
): Boolean {
	val reacted = viewers.isNotEmpty() || reactions.isNotEmpty()

	return !deleted && !reacted && comments == 0
}

internal fun textReserve(clock: Boolean, edited: Boolean): Dp {
	return when {
		!clock -> 0.dp
		edited -> 112.dp
		else -> 58.dp
	}
}
