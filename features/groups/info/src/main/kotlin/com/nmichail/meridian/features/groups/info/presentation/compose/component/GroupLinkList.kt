package com.nmichail.meridian.features.groups.info.presentation.compose.component

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.core.validation.link.webLinkLabel
import com.nmichail.meridian.features.groups.info.R
import com.nmichail.meridian.features.groups.info.data.GroupLinkPreview
import com.nmichail.meridian.features.groups.info.data.GroupLinkPreviewLoader
import com.nmichail.meridian.features.groups.info.presentation.GroupLink

@Composable
internal fun GroupLinkList(links: List<GroupLink>, modifier: Modifier = Modifier) {
	LazyColumn(modifier = modifier) {
		items(items = links, key = GroupLink::url) { link ->
			GroupLinkRow(link)
		}
	}
}

@Composable
private fun GroupLinkRow(link: GroupLink) {
	val uriHandler = LocalUriHandler.current
	val preview by produceState<GroupLinkPreview?>(initialValue = null, link.url) {
		value = GroupLinkPreviewLoader.load(link.url)
	}
	val label = webLinkLabel(link.url)
	val title = preview?.title.orEmpty().ifBlank { Uri.parse(link.url).host.orEmpty().ifBlank { label } }
	val description = preview?.description.orEmpty().ifBlank { link.description }

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable(interactionSource = null, indication = null) { uriHandler.openUri(link.url) }
			.padding(horizontal = 16.dp, vertical = 12.dp),
		horizontalArrangement = Arrangement.spacedBy(14.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		GroupLinkThumbnail(preview?.image)
		Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
			Text(
				text = title,
				style = MeridianType.bodyName,
				color = palette.textPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)

			if (description.isNotBlank()) {
				Text(
					text = description,
					style = MeridianType.bodySmall,
					color = palette.textSecondary,
					maxLines = 2,
					overflow = TextOverflow.Ellipsis,
				)
			}

			Text(
				text = label,
				style = MeridianType.bodySmall,
				color = palette.accentPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
		}
	}
}

@Composable
private fun GroupLinkThumbnail(image: ByteArray?) {
	val icon = painterResource(R.drawable.ic_group_link)
	Box(
		modifier = Modifier
			.size(54.dp)
			.clip(RoundedCornerShape(14.dp))
			.background(palette.textTertiary.copy(alpha = 0.12f)),
		contentAlignment = Alignment.Center,
	) {
		if (image == null) {
			Icon(icon, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(22.dp))
		} else {
			AsyncImage(
				model = image,
				contentDescription = null,
				error = icon,
				contentScale = ContentScale.Crop,
				modifier = Modifier.matchParentSize(),
			)
		}
	}
}