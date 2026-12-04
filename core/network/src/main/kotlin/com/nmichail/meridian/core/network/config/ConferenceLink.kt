package com.nmichail.meridian.core.network.config

import java.net.URLEncoder

fun String.withConferenceTitle(title: String): String {
	val name = title.trim()
	val base = substringBefore('?')
	if (isEmpty() || name.isEmpty()) {
		return base
	}
	return base + "?title=" + URLEncoder.encode(name, Charsets.UTF_8.name())
}
