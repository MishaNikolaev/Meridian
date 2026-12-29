package com.nmichail.meridian.core.fakenetwork

import com.nmichail.meridian.core.fakenetwork.extentions.FakeResponse
import com.nmichail.meridian.core.fakenetwork.extentions.toRegexPath

internal class FakeRoute(
	path: String,
	val respond: (FakeRequest) -> FakeResponse,
) {
	private val regexPath = path.split('/')
		.joinToString("/") { segment ->
			if (segment.startsWith('{') && segment.endsWith('}')) {
				"[^/]+"
			} else {
				Regex.escape(segment)
			}
		}
		.toRegexPath()

	fun matches(path: String): Boolean = regexPath.matches(path)
}