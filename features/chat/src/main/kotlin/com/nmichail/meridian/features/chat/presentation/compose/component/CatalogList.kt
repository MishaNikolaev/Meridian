package com.nmichail.meridian.features.chat.presentation.compose.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.catalog.CatalogAvatar
import com.nmichail.meridian.component.ui.compose.Screen
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.chat.R
import com.nmichail.meridian.shared.chat.domain.entity.CatalogChannel

@Composable
internal fun CatalogList(
	channels: List<CatalogChannel>,
	onOpen: (CatalogChannel) -> Unit,
	modifier: Modifier = Modifier,
) {
	LazyColumn(modifier = modifier.fillMaxSize()) {
		items(channels, key = { entry -> entry.id }) { entry ->
			CatalogRow(entry = entry, onOpen = onOpen)
		}
	}
}

@Composable
private fun CatalogRow(
	entry: CatalogChannel,
	onOpen: (CatalogChannel) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable { onOpen(entry) }
			.padding(horizontal = 16.dp, vertical = 8.dp),
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		CatalogAvatar(chatId = entry.id)
		Column(
			modifier = Modifier.weight(1f),
			verticalArrangement = Arrangement.spacedBy(3.dp),
		) {
			CatalogTitle(entry)
			Text(
				text = entry.preview,
				style = MeridianType.captionDefault,
				color = palette.textSecondary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
		}

		if (!entry.joined) {
			Image(
				painter = painterResource(R.drawable.ic_catalog_join),
				contentDescription = stringResource(R.string.catalog_join),
				modifier = Modifier.size(24.dp),
			)
		}
	}
}

@Composable
private fun CatalogTitle(entry: CatalogChannel) {
	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(6.dp),
	) {
		Image(
			painter = painterResource(R.drawable.ic_type_channel),
			contentDescription = null,
			modifier = Modifier.size(16.dp),
		)

		Text(
			text = entry.title,
			style = MeridianType.bodyDefault,
			color = palette.textPrimary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)

		val time = formatChatTime(entry.sentAt)

		if (time.isNotEmpty()) {
			Text(
				text = time,
				style = MeridianType.chatMeta,
				color = palette.textSecondary,
			)
		}
	}
}

@Preview
@Composable
private fun PreviewCatalogList() {
	Screen {
		CatalogList(
			channels = listOf(
				CatalogChannel(
					id = "c1000001-0001-4000-8000-000000000001",
					title = "Информационный канал",
					preview = "Объявления про мессенджер и новые функции",
					sentAt = "2026-12-21T08:15:00Z",
					unread = 0,
					joined = false,
				),
			),
			onOpen = {},
		)
	}
}
