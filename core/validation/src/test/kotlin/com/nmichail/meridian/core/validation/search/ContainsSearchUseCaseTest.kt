package com.nmichail.meridian.core.validation.search

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ContainsSearchUseCaseTest {

	private val useCase = ContainsSearchUseCase()

	@Test
	fun `folded query EXPECT contains`() {
		assertTrue(useCase(query = "person", text = "person title"))
	}

	@Test
	fun `blank query EXPECT match`() {
		assertTrue(useCase(query = "  ", text = "user"))
	}
}