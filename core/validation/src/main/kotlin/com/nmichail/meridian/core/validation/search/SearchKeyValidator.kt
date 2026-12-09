package com.nmichail.meridian.core.validation.search

object SearchKeyValidator {

	fun of(value: String): String = value.lowercase()
		.replace('ё', 'е')
		.trim()
		.replace(Regex("\\s+"), " ")
}