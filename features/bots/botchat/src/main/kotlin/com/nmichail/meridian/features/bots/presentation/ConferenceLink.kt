package com.nmichail.meridian.features.bots.presentation

import java.net.URLDecoder

internal fun conferenceCode(url: String): String? {
	val link = "meridian.mtc.ru/c/"
	val address = url.replaceFirst(Regex("^https?://", RegexOption.IGNORE_CASE), "")
	if (!address.startsWith(link, ignoreCase = true)) {
		return null
	}
	val code = address.substring(link.length).substringBefore('/').substringBefore('?').substringBefore('#')
	return code.takeIf { it.isNotEmpty() }
}

internal fun conferenceTitle(url: String): String {
	val query = url.substringAfter('?', "")
	if (query.isEmpty()) {
		return ""
	}
	val value = query.split('&').firstNotNullOfOrNull { part ->
		val key = part.substringBefore('=')
		if (!key.equals("title", ignoreCase = true)) {
			null
		} else {
			part.substringAfter('=', "")
		}
	} ?: return ""
	return URLDecoder.decode(value, Charsets.UTF_8.name())
}