package com.nmichail.meridian.core.validation.search

object MatchSearchNameValidator {

	fun matches(name: String, displayName: String, username: String): Boolean {
		val contact = SearchKeyValidator.of(name)
		if (contact.isEmpty()) {
			return false
		}
		val display = SearchKeyValidator.of(displayName)
		if (contact == display || contact == SearchKeyValidator.of(username)) {
			return true
		}
		val tokens = contact.tokens()
		return tokens.size >= 2 && tokens.all { token -> token in display.tokens() }
	}

	private fun String.tokens(): List<String> = split(' ').filter { token -> token.isNotEmpty() }
}