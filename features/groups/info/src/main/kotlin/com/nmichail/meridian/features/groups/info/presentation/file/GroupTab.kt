package com.nmichail.meridian.features.groups.info.presentation.file

import com.nmichail.meridian.shared.chat.presentation.asFile
import com.nmichail.meridian.shared.chat.presentation.mediaType

enum class GroupTab {
	Media,
	Files,
	Links,
	Voice,
}

internal fun groupTabForFile(type: String): GroupTab {
	val mime = type.mediaType()

	return when {
		!type.asFile() && (mime.startsWith("image/") || mime.startsWith("video/")) -> GroupTab.Media
		mime.startsWith("audio/") -> GroupTab.Voice
		else -> GroupTab.Files
	}
}