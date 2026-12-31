package com.nmichail.meridian.features.groups.info.presentation.compose.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.photopicker.photoRequest
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.groups.info.R
import com.nmichail.meridian.features.groups.info.presentation.file.GroupFile
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoIntent
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoState
import com.nmichail.meridian.features.groups.info.presentation.file.GroupTab
import com.nmichail.meridian.features.groups.info.presentation.file.groupTabForFile
import com.nmichail.meridian.shared.chat.presentation.mediaType
import kotlinx.coroutines.launch

@Composable
internal fun GroupMedia(
	state: GroupInfoState.Content,
	onIntent: (GroupInfoIntent) -> Unit,
) {
	val pager = rememberPagerState(initialPage = state.tab.ordinal) { GroupTab.entries.size }
	val scope = rememberCoroutineScope()
	val dispatch by rememberUpdatedState(onIntent)
	LaunchedEffect(pager) {
		snapshotFlow { pager.settledPage }.collect { index ->
			dispatch(GroupInfoIntent.ChooseTab(GroupTab.entries[index]))
		}
	}

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page)
	) {
		MediaHeader(title = state.title, photoId = state.photo, onBack = {
			onIntent(GroupInfoIntent.CloseMedia)
		}

		)
		MediaTabs(tab = GroupTab.entries[pager.currentPage]) { tab ->
			scope.launch { pager.animateScrollToPage(tab.ordinal) }
		}

		HorizontalPager(state = pager, modifier = Modifier.weight(1f), verticalAlignment = Alignment.Top) { index ->
			MediaPage(state, GroupTab.entries[index], onIntent)
		}
	}
}

@Composable
private fun MediaPage(state: GroupInfoState.Content, tab: GroupTab, onIntent: (GroupInfoIntent) -> Unit) {
	val tabFiles = state.files.filter { file -> groupTabForFile(file.type) == tab }
	val modifier = Modifier.fillMaxSize()
	when {
		tab == GroupTab.Links && state.links.isNotEmpty() -> GroupLinkList(state.links, state.previews, modifier)
		tab == GroupTab.Voice && state.voices.isNotEmpty() -> GroupVoiceList(state.voices, onIntent, modifier)
		tabFiles.isEmpty() || tab == GroupTab.Voice -> Text(
			text = stringResource(R.string.group_media_empty),
			style = MeridianType.bodyDefault,
			color = palette.textSecondary,
			textAlign = TextAlign.Center,
			modifier = Modifier
				.fillMaxWidth()
				.padding(24.dp),
		)

		tab == GroupTab.Media -> MediaGrid(files = tabFiles, onIntent = onIntent, modifier = modifier)
		else -> GroupFileList(files = tabFiles, onIntent = onIntent, modifier = modifier)
	}
}

@Composable
private fun MediaHeader(title: String, photoId: String, onBack: () -> Unit) {
	Box(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 16.dp, vertical = 14.dp)
	) {
		Image(
			painter = painterResource(UiR.drawable.ic_back),
			contentDescription = stringResource(UiR.string.error_back),
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier
				.align(Alignment.CenterStart)
				.size(16.dp)
				.clickable(onClick = onBack),
		)
		Row(
			modifier = Modifier
				.align(Alignment.Center)
				.padding(horizontal = 32.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(8.dp),
		) {
			PhotoFace(name = title, photoId = photoId, size = 32.dp)
			Text(
				text = title,
				style = MeridianType.bodyName,
				color = palette.textPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
		}
	}
}

@Composable
private fun MediaTabs(tab: GroupTab, onSelect: (GroupTab) -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.horizontalScroll(rememberScrollState())
			.selectableGroup()
			.padding(horizontal = 8.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		GroupTab.entries.forEach { item ->
			val label = when (item) {
				GroupTab.Media -> R.string.group_media
				GroupTab.Files -> R.string.group_media_files
				GroupTab.Links -> R.string.group_media_links
				GroupTab.Voice -> R.string.group_media_voice
			}
			MediaTab(label = stringResource(label), selected = tab == item) {
				onSelect(item)
			}
		}
	}
}

@Composable
private fun MediaTab(label: String, selected: Boolean, onClick: () -> Unit) {
	val bringSelectedTabIntoView = remember { BringIntoViewRequester() }
	LaunchedEffect(selected) {
		if (selected) {
			bringSelectedTabIntoView.bringIntoView()
		}
	}

	Column(
		modifier = Modifier
			.bringIntoViewRequester(bringSelectedTabIntoView)
			.selectable(
				selected = selected,
				interactionSource = null,
				indication = null,
				role = Role.Tab,
				onClick = onClick,
			)
			.padding(horizontal = 10.dp)
			.width(IntrinsicSize.Max),
		horizontalAlignment = Alignment.CenterHorizontally,
	) {
		Text(
			text = label,
			style = MeridianType.bodyDefault.copy(fontWeight = FontWeight.SemiBold),
			color = if (selected) palette.accentPrimary else palette.textSecondary,
			modifier = Modifier.padding(vertical = 12.dp),
		)
		Box(
			modifier = Modifier
				.fillMaxWidth()
				.height(3.dp)
				.then(
					if (selected) {
						Modifier
							.clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
							.background(palette.accentPrimary)
					} else {
						Modifier
					},
				),
		)
	}
}

@Composable
private fun MediaGrid(
	files: List<GroupFile>,
	onIntent: (GroupInfoIntent) -> Unit,
	modifier: Modifier = Modifier,
) {
	val context = LocalContext.current
	val pixels = with(LocalDensity.current) { 120.dp.roundToPx() }

	LazyVerticalGrid(
		columns = GridCells.Fixed(count = 3),
		modifier = modifier.fillMaxWidth(),
		horizontalArrangement = Arrangement.spacedBy(2.dp),
		verticalArrangement = Arrangement.spacedBy(2.dp),
	) {
		itemsIndexed(items = files, key = { index, file -> "$index-${file.id}" }) { _, file ->
			val mime = file.type.mediaType()
			if (mime.startsWith("video/")) {
				VideoTile(onClick = { onIntent(GroupInfoIntent.OpenSaved(file)) })
			} else {
				AsyncImage(
					model = photoRequest(context, file.id, pixels),
					contentDescription = file.name,
					contentScale = ContentScale.Crop,
					modifier = Modifier
						.aspectRatio(1f)
						.clickable { onIntent(GroupInfoIntent.OpenSaved(file)) },
				)
			}
		}
	}
}

@Composable
private fun VideoTile(onClick: () -> Unit) {
	Box(
		modifier = Modifier
			.aspectRatio(1f)
			.background(palette.surface)
			.clickable(onClick = onClick),
		contentAlignment = Alignment.Center,
	) {
		Image(
			painter = painterResource(R.drawable.ic_group_play),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier.size(22.dp),
		)
	}
}
