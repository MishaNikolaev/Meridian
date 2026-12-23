package com.nmichail.meridian.features.conversation.presentation.compose.poll

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.features.conversation.presentation.PollVoter

@Composable
internal fun PollPickRow(label: String, selected: Boolean, onClick: () -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = onClick)
			.padding(vertical = 6.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		PollMark(selected = selected)
		Text(
			text = label,
			style = MeridianType.bodyDefault,
			color = palette.textPrimary,
			modifier = Modifier.weight(1f),
		)
	}
}

@Composable
internal fun PollResultRow(
	label: String,
	count: Int,
	share: Float,
	selected: Boolean,
	faces: List<PollVoter>,
	wash: Color,
	track: Color,
	onClick: (() -> Unit)? = null,
) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
			.padding(vertical = 4.dp),
		verticalArrangement = Arrangement.spacedBy(6.dp),
	) {
		PollResultHeadline(
			label = label,
			count = count,
			selected = selected,
			faces = faces,
		)
		PollShareBar(share = share, wash = wash, track = track)
	}
}

@Composable
private fun PollResultHeadline(
	label: String,
	count: Int,
	selected: Boolean,
	faces: List<PollVoter>,
) {
	Row(
		modifier = Modifier.fillMaxWidth(),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(8.dp),
	) {
		if (selected) {
			PollMark(selected = true)
		}
		Text(
			text = label,
			style = MeridianType.bodyDefault,
			color = palette.textPrimary,
			modifier = Modifier.weight(1f),
			maxLines = 2,
			overflow = TextOverflow.Ellipsis,
		)
		if (faces.isNotEmpty()) {
			PollFaceStack(faces = faces)
		} else {
			Text(
				text = count.toString(),
				style = MeridianType.captionDefault,
				color = palette.textSecondary,
			)
		}
	}
}

@Suppress("MagicNumber")
@Composable
private fun PollFaceStack(faces: List<PollVoter>) {
	val stack = faces.take(n = 3)
	val width = 20 + (stack.size - 1) * 12

	Box(
		modifier = Modifier
			.width(width.dp)
			.height(20.dp),
	) {
		stack.forEachIndexed { index, voter ->
			Box(
				modifier = Modifier
					.offset(x = (index * 12).dp)
					.zIndex(index.toFloat())
					.size(20.dp)
					.clip(CircleShape)
					.border(width = 1.5.dp, color = palette.surface, shape = CircleShape),
			) {
				PhotoFace(
					name = voter.name,
					photoId = voter.photoId,
					size = 20.dp,
					style = MeridianType.chatMeta,
				)
			}
		}
	}
}

@Suppress("MagicNumber")
@Composable
private fun PollShareBar(share: Float, wash: Color, track: Color) {
	Box(
		modifier = Modifier
			.fillMaxWidth()
			.height(if (share > 0f) 6.dp else 3.dp)
			.clip(RoundedCornerShape(3.dp))
			.background(track.copy(alpha = 0.55f)),
	) {
		if (share > 0f) {
			Box(
				modifier = Modifier
					.fillMaxWidth(share.coerceIn(0.04f, 1f))
					.fillMaxHeight()
					.background(wash),
			)
		} else {
			Box(
				modifier = Modifier
					.size(6.dp)
					.clip(CircleShape)
					.background(wash.copy(alpha = 0.55f))
					.align(Alignment.CenterStart),
			)
		}
	}
}

@Composable
internal fun PollMark(selected: Boolean) {
	Box(
		modifier = Modifier
			.size(22.dp)
			.clip(CircleShape)
			.then(
				if (selected) {
					Modifier.background(palette.accentPrimary)
				} else {
					Modifier.border(width = 1.5.dp, color = palette.borderStrong, shape = CircleShape)
				},
			),
		contentAlignment = Alignment.Center,
	) {
		if (selected) {
			Image(
				painter = painterResource(R.drawable.ic_message_check),
				contentDescription = null,
				colorFilter = ColorFilter.tint(palette.textOnAccent),
				modifier = Modifier.size(12.dp),
			)
		}
	}
}

@Composable
internal fun PollAction(text: String, enabled: Boolean, onClick: () -> Unit) {
	Text(
		text = text,
		style = MeridianType.bodyName,
		color = if (enabled) palette.accentPrimary else palette.textSecondary,
		textAlign = TextAlign.Center,
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(14.dp))
			.background(palette.accentPrimary.copy(alpha = if (enabled) 0.10f else 0.05f))
			.clickable(enabled = enabled, onClick = onClick)
			.padding(vertical = 12.dp),
	)
}

@Composable
internal fun PollVotesLink(text: String, enabled: Boolean, onClick: () -> Unit) {
	Text(
		text = text,
		style = MeridianType.bodyName,
		color = if (enabled) palette.accentPrimary else palette.textSecondary,
		textAlign = TextAlign.Center,
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(14.dp))
			.background(palette.accentPrimary.copy(alpha = if (enabled) 0.10f else 0.05f))
			.clickable(enabled = enabled, onClick = onClick)
			.padding(vertical = 12.dp),
	)
}

@Suppress("MagicNumber")
internal fun pollBarColor(
	revealed: Boolean,
	index: Int,
	correct: Int,
	picked: Int,
	accent: Color,
): Color = when {
	revealed && index == correct -> Color(color = 0xFF3EBE5A)
	revealed && index == picked -> Color(color = 0xFFE15B64)
	else -> accent
}

@Suppress("MagicNumber")
internal fun pollBarShare(total: Int, count: Int, revealed: Boolean, index: Int, correct: Int): Float {
	val share = if (total == 0) 0f else count.toFloat() / total
	return if (revealed && index == correct && share == 0f) 0.08f else share
}
