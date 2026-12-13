package com.nmichail.meridian.core.validation.link

private const val LINK_LABEL_LIMIT = 60
private val webLinkPattern = Regex("""\bhttps?://[^\s<>"\p{Cntrl}]+""", RegexOption.IGNORE_CASE)

data class WebLink(val url: String, val range: IntRange)

fun findWebLinks(text: String): Sequence<WebLink> = webLinkPattern.findAll(text).mapNotNull { match ->
	val url = trimWebLink(match.value)
	if (url.substringAfter("://").substringBefore('/').substringBefore('?').substringBefore('#').isEmpty()) {
		null
	} else {
		WebLink(url, match.range.first until match.range.first + url.length)
	}
}

fun webLinkLabel(url: String): String = if (url.codePointCount(0, url.length) > LINK_LABEL_LIMIT) {
	url.substring(0, url.offsetByCodePoints(0, LINK_LABEL_LIMIT)) + "…"
} else {
	url
}

private fun trimWebLink(value: String): String {
	val trimmed = value.trimEnd('.', ',', ';', '!', '?', ']', '}')
	val extraParentheses = trimmed.count { it == ')' } - trimmed.count { it == '(' }
	val trailingParentheses = trimmed.takeLastWhile { it == ')' }.length
	return trimmed.dropLast(extraParentheses.coerceIn(0, trailingParentheses))
}