package com.nmichail.meridian.core.validation.subtitle

object SubtitleValidator {

	fun of(company: String, title: String, corporate: Boolean): String = when {
		corporate -> title.ifBlank { company }
		company.isNotBlank() && title.isNotBlank() -> "$company $title"
		else -> company.ifBlank { title }
	}
}