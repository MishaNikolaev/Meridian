package com.nmichail.meridian.features.groups.info.presentation.file

import com.nmichail.meridian.core.validation.search.ContainsSearchValidator
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine

internal fun findMessages(lines: List<ChatLine>, query: String): List<ChatLine> {
	if (query.isBlank()) {
		return emptyList()
	}

	return lines.filter { line ->
		!line.deleted && !line.service && line.vote == null && line.end == null &&
			(ContainsSearchValidator.contains(query, line.text) || ContainsSearchValidator.contains(query, line.fileName))
	}
}