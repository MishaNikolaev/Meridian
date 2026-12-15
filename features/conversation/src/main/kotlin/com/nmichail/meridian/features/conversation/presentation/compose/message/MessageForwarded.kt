package com.nmichail.meridian.features.conversation.presentation.compose.message

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine

@Composable
internal fun MessageForwarded(
	line: ChatLine,
	outgoing: Boolean,
) {
	val from = line.forwardFrom
	if (from.isNullOrBlank()) {
		return
	}

	val secondary = if (outgoing) {
		palette.chatOutgoingText.copy(alpha = 0.72f)
	} else {
		palette.textSecondary
	}

	Column(
		modifier = Modifier.fillMaxWidth(),
		verticalArrangement = Arrangement.spacedBy(4.dp),
	) {
		Text(
			text = stringResource(R.string.conversation_forwarded),
			style = MeridianType.captionDefault,
			color = secondary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
		)

		Row(
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(6.dp),
		) {
			PhotoFace(
				name = from,
				photoId = line.forwardPhotoId,
				size = 18.dp,
				style = MeridianType.captionDefault,
			)

			Text(
				text = from,
				style = MeridianType.bodySmall.copy(fontWeight = FontWeight.Medium),
				color = secondary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
		}
	}
}