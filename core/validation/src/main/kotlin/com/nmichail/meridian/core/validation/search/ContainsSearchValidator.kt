package com.nmichail.meridian.core.validation.search

object ContainsSearchValidator {

	fun contains(query: String, text: String): Boolean {
		val needle = SearchKeyValidator.of(query)
		if (needle.isEmpty()) {
			return true
		}
		return SearchKeyValidator.of(text).contains(needle)
	}
}