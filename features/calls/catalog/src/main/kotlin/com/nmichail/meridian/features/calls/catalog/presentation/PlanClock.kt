package com.nmichail.meridian.features.calls.catalog.presentation

import com.nmichail.meridian.features.calls.catalog.R
import com.nmichail.meridian.shared.busy.domain.entity.BusyPerson
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

const val PLAN_DAYS = 7
private const val FIRST_HOUR = 9
private const val SHORT_MINUTES = 30
private const val HOUR_MINUTES = 60
private const val LONG_MINUTES = 90
private const val HALF_DAY_MINUTES = 180
private const val LONG_DAY_MINUTES = 360

private val lengthMinutes = listOf(
	SHORT_MINUTES,
	HOUR_MINUTES,
	LONG_MINUTES,
	HALF_DAY_MINUTES,
	LONG_DAY_MINUTES,
)

val planSlotLabels = listOf(
	R.string.calls_slot_09_10,
	R.string.calls_slot_10_11,
	R.string.calls_slot_11_12,
	R.string.calls_slot_12_13,
	R.string.calls_slot_13_14,
	R.string.calls_slot_14_15,
	R.string.calls_slot_15_16,
	R.string.calls_slot_16_17,
	R.string.calls_slot_17_18,
	R.string.calls_slot_18_19,
)

private val labels = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("ru"))

fun planDate(index: Int): String = LocalDate.now().plusDays(index.toLong()).toString()

fun planLabel(index: Int): String {
	val text = LocalDate.now().plusDays(index.toLong()).format(labels)
	return text.replaceFirstChar { char -> char.titlecase(Locale.forLanguageTag("ru")) }
}

fun planNumber(index: Int): String = LocalDate.now().plusDays(index.toLong()).dayOfMonth.toString()

fun openSlots(busyPersons: List<BusyPerson>): List<Int> =
	planSlotLabels.filterIndexed { index, _ ->
		busyPersons.none { person -> index in person.slots }
	}

fun planStartsAt(day: Int, slot: Int?, now: LocalDateTime): Long {
	val date = now.toLocalDate().plusDays(day.toLong())
	val start = if (slot == null) date.atStartOfDay() else date.atTime(FIRST_HOUR + slot, 0)
	return start.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
}

fun planEndsAt(day: Int, slot: Int?, length: Int, now: LocalDateTime): Long {
	val date = now.toLocalDate().plusDays(day.toLong())
	val end = if (slot == null) {
		date.plusDays(1).atStartOfDay()
	} else {
		val minutes = lengthMinutes.getOrElse(length) { HOUR_MINUTES }
		date.atTime(FIRST_HOUR + slot, 0).plusMinutes(minutes.toLong())
	}
	return end.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
}

fun passedSlots(day: Int, now: LocalTime): Set<Int> {
	if (day != 0) {
		return emptySet()
	}
	return planSlotLabels.indices.filter { index ->
		!now.isBefore(LocalTime.of(FIRST_HOUR + index, 0))
	}.toSet()
}