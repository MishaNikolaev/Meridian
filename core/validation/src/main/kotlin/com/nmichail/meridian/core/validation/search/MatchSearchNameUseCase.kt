package com.nmichail.meridian.core.validation.search

import javax.inject.Inject

class MatchSearchNameUseCase @Inject constructor() {

	operator fun invoke(name: String, displayName: String, username: String): Boolean =
		MatchSearchNameValidator.matches(name, displayName, username)
}