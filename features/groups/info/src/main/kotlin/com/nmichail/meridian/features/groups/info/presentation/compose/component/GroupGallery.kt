package com.nmichail.meridian.features.groups.info.presentation.compose.component

import androidx.compose.runtime.Composable
import com.nmichail.meridian.component.photo.MediaItem
import com.nmichail.meridian.component.photo.MediaPager
import com.nmichail.meridian.features.groups.info.presentation.file.GroupFile
import com.nmichail.meridian.shared.chat.presentation.asFile
import com.nmichail.meridian.shared.chat.presentation.mediaType

@Composable
internal fun GroupGallery(
	files: List<GroupFile>,
	photoId: String,
	onClose: () -> Unit,
	onPlay: (GroupFile) -> Unit,
) {
	val items = files.mapNotNull { file -> file.mediaItem() }

	MediaPager(
		items = items,
		currentId = photoId,
		onClose = onClose,
		onPlay = { item ->
			val file = files.firstOrNull { entry -> entry.id == item.id } ?: return@MediaPager

			onPlay(file)
		},
	)
}

private fun GroupFile.mediaItem(): MediaItem? {
	if (type.asFile()) {
		return null
	}

	return when {
		type.mediaType().startsWith("image/") -> MediaItem(id = id, name = name, type = type, video = false)
		type.mediaType().startsWith("video/") -> MediaItem(id = id, name = name, type = type, video = true)
		else -> null
	}
}