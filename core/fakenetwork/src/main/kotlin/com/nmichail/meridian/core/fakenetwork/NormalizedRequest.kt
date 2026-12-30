package com.nmichail.meridian.core.fakenetwork

private const val REQUEST_PARTS_SEPARATOR = ' '
private const val PATH_SEPARATOR = "/"
private const val QUERY_SEPARATOR = '?'
private const val QUERY_PARAMETERS_SEPARATOR = '&'

internal class NormalizedRequest private constructor(
	val method: String,
	val path: String,
	val query: String?,
) {

	val key: String = buildKey()
	val keyIgnoringQuery: String = buildKey(query = null)

	companion object {

		fun from(method: String, path: String, query: String?): NormalizedRequest {
			return NormalizedRequest(
				method = normalizeMethod(method),
				path = normalizePath(path),
				query = normalizeQuery(query),
			)
		}
	}

	private fun buildKey(query: String? = this.query): String {
		return buildString {
			append(method)
			append(REQUEST_PARTS_SEPARATOR)
			append(path)
			query?.let {
				append(QUERY_SEPARATOR)
				append(it)
			}
		}
	}
}

internal fun normalizeMethod(method: String): String = method.trim().uppercase()

internal fun normalizePath(path: String): String = path.trim().removeSuffix(PATH_SEPARATOR)

private fun normalizeQuery(query: String?): String? {
	if (query.isNullOrBlank()) {
		return null
	}

	return query.split(QUERY_PARAMETERS_SEPARATOR)
		.filter(String::isNotBlank)
		.sorted()
		.joinToString(QUERY_PARAMETERS_SEPARATOR.toString())
}