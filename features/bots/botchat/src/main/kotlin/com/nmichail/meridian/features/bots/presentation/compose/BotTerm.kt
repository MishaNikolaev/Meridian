package com.nmichail.meridian.features.bots.presentation.compose

import java.time.LocalDate
import java.time.format.DateTimeParseException

internal fun botTerm(line: String): String {
	val match = TERM.matchEntire(line.trim()) ?: return line
	return try {
		val start = LocalDate.parse(match.groupValues[1])
		val end = match.groupValues[2]
		if (end.isBlank()) dayLabel(start) else rangeLabel(start, LocalDate.parse(end))
	} catch (_: DateTimeParseException) {
		line
	}
}

private fun rangeLabel(start: LocalDate, end: LocalDate): String {
	if (start.month == end.month && start.year == end.year) {
		return "${start.dayOfMonth} - ${end.dayOfMonth} ${MONTHS[start.monthValue - 1]}"
	}
	return "${dayLabel(start)} - ${dayLabel(end)}"
}

private fun dayLabel(day: LocalDate): String =
	"${day.dayOfMonth} ${MONTHS[day.monthValue - 1]}"

private val TERM = Regex("""^(\d{4}-\d{2}-\d{2})(?: [-–] (\d{4}-\d{2}-\d{2}))?$""")

private val MONTHS = listOf(
	"января",
	"февраля",
	"марта",
	"апреля",
	"мая",
	"июня",
	"июля",
	"августа",
	"сентября",
	"октября",
	"ноября",
	"декабря",
)