package com.nmichail.meridian.core.validation.search

object ContainsSearchValidator {

	fun contains(query: String, text: String): Boolean {
		val query = SearchKeyValidator.of(query)
		if (query.isEmpty()) {
			return true
		}
		return SearchKeyValidator.of(text).contains(query)
	}
}