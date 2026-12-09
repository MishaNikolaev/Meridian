package com.nmichail.meridian.core.validation.subtitle

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SubtitleUseCaseTest {

	private val useCase = SubtitleUseCase()

	@Test
	fun `corporate title EXPECT title`() {
		assertEquals("title", useCase(company = "company", title = "title", corporate = true))
	}

	@Test
	fun `corporate blank title EXPECT company`() {
		assertEquals("company", useCase(company = "company", title = "", corporate = true))
	}

	@Test
	fun `company and title EXPECT both`() {
		assertEquals(
			"company title",
			useCase(company = "company", title = "title", corporate = false),
		)
	}

	@Test
	fun `company EXPECT company`() {
		assertEquals("company", useCase(company = "company", title = "", corporate = false))
	}
}