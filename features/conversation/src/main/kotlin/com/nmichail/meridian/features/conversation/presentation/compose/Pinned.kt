package com.nmichail.meridian.features.conversation.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine

@Composable
internal fun pinnedText(line: ChatLine?): String? {
	if (line == null) {
		return null
	}

	if (line.id == "hello") {
		return stringResource(R.string.conversation_greeting)
	}

	return line.poll?.question ?: line.text
}

internal fun alivePins(pinnedId: List<String>, lines: List<ChatLine>): List<String> =
	pinnedId.filter { id ->
		lines.any { line -> line.id == id && !line.deleted }
	}

internal fun List<String>.activeAt(index: Int): String? =
	getOrNull(index.coerceIn(0, (size - 1).coerceAtLeast(0)))

internal fun List<String>.pinIndex(activePin: String?): Int =
	if (isEmpty()) 1 else activePin?.let { indexOf(it) + 1 } ?: 1

internal fun List<String>.nextIndex(activePin: String?): Int {
	if (size <= 1) {
		return 0
	}

	val current = activePin?.let { indexOf(it) } ?: 0

	return (current + 1) % size
}