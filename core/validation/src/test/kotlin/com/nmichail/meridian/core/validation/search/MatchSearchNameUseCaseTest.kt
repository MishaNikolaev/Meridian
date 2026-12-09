package com.nmichail.meridian.core.validation.search

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MatchSearchNameUseCaseTest {

	private val useCase = MatchSearchNameUseCase()

	@Test
	fun `reordered name EXPECT match`() {
		assertTrue(
			useCase(
				name = "user person",
				displayName = "person user name",
				username = "user",
			),
		)
	}

	@Test
	fun `single token EXPECT no match`() {
		assertFalse(
			useCase(
				name = "person",
				displayName = "person user name",
				username = "user",
			),
		)
	}
}