package com.nmichail.meridian.features.groups.info.presentation.file

import com.nmichail.meridian.core.validation.link.findWebLinks
import com.nmichail.meridian.shared.chat.domain.entity.ChatLine

data class GroupLink(
	val url: String,
	val description: String
)

internal fun groupLinks(lines: List<ChatLine>): List<GroupLink> = lines.asReversed().asSequence()
	.filterNot { line -> line.deleted || line.service }
	.flatMap { line ->
		val links = findWebLinks(line.text).toList()
		val description = StringBuilder(line.text).apply {
			links.asReversed().forEach { link -> delete(link.range.first, link.range.last + 1) }
		}.toString().trim().takeIf { text -> text.any(Char::isLetterOrDigit) }.orEmpty()
		links.map { link -> GroupLink(url = link.url, description = description) }
	}
	.distinctBy(GroupLink::url)
	.toList()
