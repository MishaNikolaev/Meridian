package com.nmichail.meridian.shared.dateconverter

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.ZoneId
import java.util.Date

class DateConverterTest {

	private val dateConverter: DateConverter = DateConverterImpl()
	private val date = "2024-01-03T10:49:00.000000000Z"

	@Test
	fun `time EXPECT hours`() {
		val actual = dateConverter.setFormat(date = date, pattern = DatePattern.TIME, zoneId = ZoneId.of("UTC"))

		assertEquals("10:49", actual)
	}

	@Test
	fun `time in utc+7 EXPECT hours`() {
		val actual = dateConverter.setFormat(date = date, pattern = DatePattern.TIME, zoneId = ZoneId.of("UTC+7"))

		assertEquals("17:49", actual)
	}

	@Test
	fun `day EXPECT date`() {
		val actual = dateConverter.setFormat(date = date, pattern = DatePattern.DAY, zoneId = ZoneId.of("UTC"))

		assertEquals("03", actual)
	}

	@Test
	fun `month EXPECT month`() {
		val actual = dateConverter.setFormat(date = date, pattern = DatePattern.MONTH, zoneId = ZoneId.of("UTC"))

		assertEquals("01", actual)
	}

	@Test
	fun `date EXPECT instant`() {
		val actual = dateConverter.convertToDate(date)

		assertEquals(Date(1704278940000), actual)
	}
}