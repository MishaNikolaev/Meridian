package com.nmichail.meridian.features.groups.info.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.catalog.CatalogAvatar
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.groups.info.R
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoIntent
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoState

@Composable
internal fun ChannelCard(
	card: GroupInfoState.Content,
	onIntent: (GroupInfoIntent) -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page)
			.verticalScroll(rememberScrollState()),
	) {
		ChannelCardToolbar(onIntent)

		Column(
			modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			ChannelIdentity(card)
			if (card.description.isNotEmpty()) {
				ChannelInfoCard(
					label = stringResource(R.string.group_channel_description),
					text = card.description,
				)
			}
		}
	}
}

@Composable
private fun ChannelCardToolbar(onIntent: (GroupInfoIntent) -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 8.dp, vertical = 6.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Image(
			painter = painterResource(UiR.drawable.ic_back),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier
				.size(24.dp)
				.clickable { onIntent(GroupInfoIntent.Back) }
				.padding(4.dp),
		)
	}
}

@Composable
private fun ChannelIdentity(card: GroupInfoState.Content) {
	Column(
		modifier = Modifier.fillMaxWidth(),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(6.dp),
	) {
		CatalogAvatar(
			chatId = card.chatId,
			size = 88.dp,
			style = MeridianType.titleSection,
		)

		Text(
			text = card.title,
			style = MeridianType.titleSection,
			color = palette.textPrimary,
			textAlign = TextAlign.Center,
		)

		Text(
			text = stringResource(R.string.group_channel),
			style = MeridianType.bodySmall,
			color = palette.textSecondary,
			textAlign = TextAlign.Center,
		)
	}
}

@Composable
private fun ChannelInfoCard(label: String, text: String) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(20.dp))
			.background(palette.surface)
			.padding(horizontal = 16.dp, vertical = 14.dp),
		verticalArrangement = Arrangement.spacedBy(4.dp),
	) {
		Text(
			text = label,
			style = MeridianType.bodySmall,
			color = palette.textSecondary
		)

		Text(
			text = text,
			style = MeridianType.bodyRegular,
			color = palette.textPrimary
		)
	}
}