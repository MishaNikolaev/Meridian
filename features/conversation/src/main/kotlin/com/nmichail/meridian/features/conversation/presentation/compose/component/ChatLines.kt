package com.nmichail.meridian.features.conversation.presentation.compose.component

import com.nmichail.meridian.shared.chat.domain.entity.ChatLine

internal fun List<ChatLine>.keepingEdits(edited: List<ChatLine>): List<ChatLine> {
	val saved = edited.associateBy { line -> line.id }
	return map { line ->
		val previous = saved[line.id]
		val loudness = previous?.loudness?.takeIf { bars -> bars.isNotEmpty() } ?: line.loudness
		if (previous == null || !previous.edited || line.deleted) {
			line.copy(loudness = loudness)
		} else {
			line.copy(text = previous.text, edited = true, loudness = loudness)
		}
	}
}
