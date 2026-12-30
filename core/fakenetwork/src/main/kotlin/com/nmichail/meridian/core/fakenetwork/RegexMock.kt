package com.nmichail.meridian.core.fakenetwork

internal data class RegexMock(
	val method: String,
	val pathRegex: Regex,
	val queryRegex: Regex?,
	val responses: ResponseSequence,
) {

	fun matches(request: NormalizedRequest): Boolean =
		method == request.method
			&& pathRegex.matches(request.path)
			&& (queryRegex?.matches(request.query.orEmpty()) ?: true)

	fun hasSameRequestPattern(other: RegexMock): Boolean {
		return method == other.method &&
			pathRegex.pattern == other.pathRegex.pattern &&
			pathRegex.options == other.pathRegex.options &&
			queryRegex?.pattern == other.queryRegex?.pattern &&
			queryRegex?.options == other.queryRegex?.options
	}
}