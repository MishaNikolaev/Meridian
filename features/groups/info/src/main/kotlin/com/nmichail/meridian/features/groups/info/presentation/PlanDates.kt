package com.nmichail.meridian.features.groups.info.presentation

import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private const val SPRINT_YEAR = 2026
private const val SPRINT_MONTH = 12
private const val SPRINT_FROM = 15
private const val SPRINT_TO = 28

@Suppress("MagicNumber")
internal fun planDays(tasks: List<JiraIssue>, scale: PlanScale, today: LocalDate): List<LocalDate> {
	val start = when (scale) {
		PlanScale.Week -> today.minusDays(3)
		PlanScale.Sprint -> sprintStart(tasks)
		PlanScale.Month -> today.withDayOfMonth(1)
	}
	val end = when (scale) {
		PlanScale.Week -> today.plusDays(3)
		PlanScale.Sprint -> sprintEnd(tasks)
		PlanScale.Month -> today.withDayOfMonth(today.lengthOfMonth())
	}
	val days = mutableListOf<LocalDate>()
	var day = start
	while (!day.isAfter(end)) {
		days += day
		day = day.plusDays(1)
	}

	return days
}

internal fun parseDay(value: String): LocalDate? =
	try {
		LocalDate.parse(value)
	} catch (_: Exception) {
		null
	}

internal fun taskStart(task: JiraIssue, fallback: LocalDate): LocalDate =
	parseDay(task.start) ?: parseDay(task.due) ?: fallback

internal fun taskEnd(task: JiraIssue, fallback: LocalDate): LocalDate =
	parseDay(task.due) ?: parseDay(task.start) ?: fallback

internal fun dayCount(task: JiraIssue): Int {
	val start = parseDay(task.start) ?: return 0
	val due = parseDay(task.due) ?: return 0
	return ChronoUnit.DAYS.between(start, due).toInt() + 1
}

internal fun formatRange(task: JiraIssue): String {
	val start = parseDay(task.start)
	val due = parseDay(task.due)
	if (start == null && due == null) {
		return ""
	}
	val from = start ?: due
	val to = due ?: start
	return "${from!!.dayOfMonth} – ${to!!.dayOfMonth} ${to.format(DateTimeFormatter.ofPattern("MMMM"))}"
}

private fun sprintStart(tasks: List<JiraIssue>): LocalDate =
	tasks.mapNotNull { parseDay(it.start) }.minOrNull() ?: LocalDate.of(SPRINT_YEAR, SPRINT_MONTH, SPRINT_FROM)

private fun sprintEnd(tasks: List<JiraIssue>): LocalDate =
	tasks.mapNotNull { parseDay(it.due) }.maxOrNull() ?: LocalDate.of(SPRINT_YEAR, SPRINT_MONTH, SPRINT_TO)