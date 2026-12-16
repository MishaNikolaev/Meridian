package com.nmichail.meridian.features.conversation.presentation.compose.attach

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.component.ui.R as UiR

@Composable
internal fun AttachHandle() {
	Box(
		modifier = Modifier
			.fillMaxWidth()
			.padding(top = 8.dp, bottom = 4.dp),
		contentAlignment = Alignment.Center,
	) {
		Box(
			modifier = Modifier
				.width(36.dp)
				.height(4.dp)
				.clip(RoundedCornerShape(2.dp))
				.background(palette.textSecondary.copy(alpha = 0.35f)),
		)
	}
}

@Composable
internal fun AttachHeader(
	tab: AttachTab,
	onClose: () -> Unit,
) {
	val title = when (tab) {
		AttachTab.Gallery -> stringResource(R.string.conversation_attach_media)
		AttachTab.Files -> stringResource(R.string.conversation_attach_file)
		AttachTab.Poll -> stringResource(R.string.conversation_attach_poll)
	}

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 4.dp, vertical = 4.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Box(
			modifier = Modifier
				.size(44.dp)
				.clickable(onClick = onClose),
			contentAlignment = Alignment.Center,
		) {
			Image(
				painter = painterResource(UiR.drawable.ic_close),
				contentDescription = null,
				colorFilter = ColorFilter.tint(palette.textSecondary),
				modifier = Modifier.size(14.dp),
			)
		}
		Text(
			text = title,
			style = MeridianType.bodyName,
			color = palette.textPrimary,
			textAlign = TextAlign.Center,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)
		Spacer(modifier = Modifier.size(44.dp))
	}
}

@Composable
internal fun AttachNavBar(
	tab: AttachTab,
	onTab: (AttachTab) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.surface)
			.navigationBarsPadding(),
	) {
		HorizontalDivider(color = palette.field, thickness = 1.dp)
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(top = 8.dp, bottom = 12.dp),
			verticalAlignment = Alignment.Top,
		) {
			NavItem(
				icon = R.drawable.ic_gallery,
				text = stringResource(R.string.conversation_attach_gallery),
				selected = tab == AttachTab.Gallery,
				onClick = { onTab(AttachTab.Gallery) },
				modifier = Modifier.weight(1f),
			)
			NavItem(
				icon = R.drawable.ic_file,
				text = stringResource(R.string.conversation_attach_file),
				selected = tab == AttachTab.Files,
				onClick = { onTab(AttachTab.Files) },
				modifier = Modifier.weight(1f),
			)
			NavItem(
				icon = R.drawable.ic_poll,
				text = stringResource(R.string.conversation_attach_poll),
				selected = tab == AttachTab.Poll,
				onClick = { onTab(AttachTab.Poll) },
				modifier = Modifier.weight(1f),
			)
		}
	}
}

@Composable
private fun NavItem(
	icon: Int,
	text: String,
	selected: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
) {
	val tint = if (selected) palette.textPrimary else palette.textSecondary

	Column(
		modifier = modifier
			.clickable(onClick = onClick)
			.padding(horizontal = 2.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Image(
			painter = painterResource(icon),
			contentDescription = null,
			colorFilter = ColorFilter.tint(tint),
			modifier = Modifier.size(20.dp),
		)
		Spacer(modifier = Modifier.height(4.dp))
		Text(
			text = text,
			style = MeridianType.chatMeta,
			color = tint,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			textAlign = TextAlign.Center,
		)
	}
}
