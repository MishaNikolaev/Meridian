package com.nmichail.meridian.features.notifications.presentation.compose

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val zone = ZoneId.systemDefault()
private val hours = DateTimeFormatter.ofPattern("HH:mm")
private val dayHours = DateTimeFormatter.ofPattern("dd.MM HH:mm")

internal fun formatNotificationTime(millis: Long): String {
	val time = Instant.ofEpochMilli(millis).atZone(zone)
	return if (time.toLocalDate() == LocalDate.now(zone)) {
		time.format(hours)
	} else {
		time.format(dayHours)
	}
}
