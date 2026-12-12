package com.nmichail.meridian.features.search.presentation.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

internal fun highlight(text: String, query: String, color: Color): AnnotatedString {
	val query = query.trim()
	if (query.isEmpty()) {
		return AnnotatedString(text)
	}

	val builder = AnnotatedString.Builder()
	var index = 0
	while (index < text.length) {
		val found = text.indexOf(query, startIndex = index, ignoreCase = true)
		if (found < 0) {
			builder.append(text.substring(index))
			return builder.toAnnotatedString()
		}

		builder.append(text.substring(index, found))
		builder.withStyle(SpanStyle(color = color, fontWeight = FontWeight.SemiBold)) {
			append(text.substring(found, found + query.length))
		}
		index = found + query.length
	}

	return builder.toAnnotatedString()
}