package com.nmichail.meridian.component.ui.status

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.nmichail.meridian.component.ui.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun statusNote(
	online: Boolean,
	lastSeenAt: String,
	onlineShown: Boolean,
): String {
	if (online) {
		return if (onlineShown) stringResource(R.string.status_online) else ""
	}

	val seen = parseSeen(lastSeenAt) ?: return stringResource(R.string.status_seen_long)
	val zone = ZoneId.systemDefault()
	val seenDate = seen.atZone(zone).toLocalDate()
	val today = LocalDate.now(zone)
	val time = seen.atZone(zone).format(DateTimeFormatter.ofPattern("HH:mm"))

	return when (seenDate) {
		today -> stringResource(R.string.status_seen_today, time)
		today.minusDays(1) -> stringResource(R.string.status_seen_yesterday, time)
		else -> stringResource(R.string.status_seen_date, dayLabel(seenDate, today))
	}
}

private fun parseSeen(value: String): Instant? {
	if (value.isBlank()) {
		return null
	}

	return try {
		Instant.parse(value)
	} catch (_: Exception) {
		null
	}
}

private fun dayLabel(seen: LocalDate, today: LocalDate): String {
	val locale = Locale.forLanguageTag("ru")
	val pattern = if (seen.year == today.year) "d MMMM" else "d MMMM yyyy"

	return seen.format(DateTimeFormatter.ofPattern(pattern, locale))
}
