package com.nmichail.meridian.shared.dateconverter

import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import javax.inject.Inject

interface DateConverter {

	fun setFormat(date: String, pattern: DatePattern, zoneId: ZoneId): String

	fun convertToDate(date: String): Date
}

class DateConverterImpl @Inject constructor() : DateConverter {

	override fun setFormat(date: String, pattern: DatePattern, zoneId: ZoneId): String =
		OffsetDateTime.ofInstant(convertToDate(date).toInstant(), zoneId)
			.format(DateTimeFormatter.ofPattern(pattern.pattern))

	override fun convertToDate(date: String): Date =
		Date(Instant.parse(date).toEpochMilli())
}