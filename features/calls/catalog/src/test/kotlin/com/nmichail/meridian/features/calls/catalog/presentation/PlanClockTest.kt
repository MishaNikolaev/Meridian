package com.nmichail.meridian.features.calls.catalog.presentation

import com.nmichail.meridian.shared.calls.domain.entity.FinishedConference
import com.nmichail.meridian.shared.calls.domain.entity.PlannedConference
import com.nmichail.meridian.shared.calls.domain.entity.plusPassed
import com.nmichail.meridian.shared.calls.domain.entity.upcoming
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PlanClockTest {

	@Test
	fun `evening EXPECT 18 slot passed`() {
		assertTrue(9 in passedSlots(day = 0, now = LocalTime.of(18, 53)))
	}

	@Test
	fun `before 18 EXPECT 18 slot open`() {
		assertFalse(9 in passedSlots(day = 0, now = LocalTime.of(17, 59)))
	}

	@Test
	fun `tomorrow EXPECT no passed slots`() {
		assertEquals(emptySet<Int>(), passedSlots(day = 1, now = LocalTime.of(18, 53)))
	}

	@Test
	fun `hour length EXPECT ends an hour after the slot`() {
		val now = LocalDateTime.of(2026, 12, 9, 12, 0)
		val expected = LocalDateTime.of(2026, 12, 9, 19, 0)
			.atZone(ZoneId.systemDefault())
			.toInstant()
			.toEpochMilli()

		assertEquals(expected, planEndsAt(day = 0, slot = 9, length = 1, now = now))
	}

	@Test
	fun `past end EXPECT dropped`() {
		val conference = PlannedConference(
			code = "room",
			title = "Демо",
			details = "",
			photoId = "",
			organizerId = "self",
			guests = emptyList(),
			startsAt = 0,
			endsAt = 1,
		)

		assertEquals(emptyList<PlannedConference>(), listOf(conference).upcoming(now = 2))
	}

	@Test
	fun `past plan EXPECT finished code`() {
		val conference = PlannedConference(
			code = "room",
			title = "Демо",
			details = "",
			photoId = "",
			organizerId = "self",
			guests = emptyList(),
			startsAt = 1,
			endsAt = 2,
		)

		assertEquals("room", emptyList<FinishedConference>().plusPassed(listOf(conference)).single().code)
	}
}
