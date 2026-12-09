package com.nmichail.meridian.core.validation.search

import javax.inject.Inject

class ContainsSearchUseCase @Inject constructor() {

	operator fun invoke(query: String, text: String): Boolean = ContainsSearchValidator.contains(query, text)
}