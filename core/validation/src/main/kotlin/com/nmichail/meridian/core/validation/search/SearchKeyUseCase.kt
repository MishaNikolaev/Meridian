package com.nmichail.meridian.core.validation.search

import javax.inject.Inject

class SearchKeyUseCase @Inject constructor() : (String) -> String {

	override fun invoke(value: String): String = SearchKeyValidator.of(value)
}