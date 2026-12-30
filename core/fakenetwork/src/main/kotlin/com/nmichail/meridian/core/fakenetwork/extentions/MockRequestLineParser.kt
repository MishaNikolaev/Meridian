package com.nmichail.meridian.core.fakenetwork.extentions

import com.nmichail.meridian.core.fakenetwork.models.ParsedRequest
import com.nmichail.meridian.core.fakenetwork.normalizeMethod
import com.nmichail.meridian.core.fakenetwork.normalizePath

private const val REQUEST_PARTS_SEPARATOR = ' '
private const val PATH_SEPARATOR = "/"
private const val QUERY_SEPARATOR = '?'

private val REGEX_MARKER = Regex(
	pattern = """\\.|\.\*|\.\+|\[[^]]+](?:[?*+]|\{\d+(?:,\d*)?\})|""" +
		"""\([^)]*[|][^)]*\)|\([^)]*\)(?:[?*+]|\{\d+(?:,\d*)?\})""",
)

internal fun parseRequest(requestLine: String): ParsedRequest {
	val (method, pathWithQuery) = splitMethodAndRest(requestLine)
	val (path, query) = splitPathAndQuery(pathWithQuery)

	require(path.isNotBlank() && path.startsWith(PATH_SEPARATOR)) { "path don't start with /" }

	return ParsedRequest(method, path, query)
}

internal fun ParsedRequest.containsRegex() = REGEX_MARKER.containsMatchIn(path) ||
	query?.let(REGEX_MARKER::containsMatchIn) == true

private fun splitMethodAndRest(requestLine: String): Pair<String, String> {
	val trimmed = requestLine.trim()
	val separatorIndex = trimmed.indexOf(REQUEST_PARTS_SEPARATOR)

	require(separatorIndex > 0) { "REST method not found" }

	val method = normalizeMethod(trimmed.take(separatorIndex))
	val rest = trimmed.substring(separatorIndex + 1).trim()

	require(rest.isNotEmpty()) { "path empty" }

	return method to rest
}

private fun splitPathAndQuery(pathWithQuery: String): Pair<String, String?> {
	val queryStartIndex = pathWithQuery.indexOf(QUERY_SEPARATOR)
	return if (queryStartIndex >= 0) {
		normalizePath(pathWithQuery.take(queryStartIndex)) to
			pathWithQuery.substring(queryStartIndex + 1)
	} else {
		normalizePath(pathWithQuery) to null
	}
}