package com.nmichail.meridian.core.validation.subtitle

import javax.inject.Inject

class SubtitleUseCase @Inject constructor() {

	operator fun invoke(company: String, title: String, corporate: Boolean): String =
		SubtitleValidator.of(company, title, corporate)
}