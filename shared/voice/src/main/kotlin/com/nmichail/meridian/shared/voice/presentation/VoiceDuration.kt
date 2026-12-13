package com.nmichail.meridian.shared.voice.presentation

private const val SECONDS_PER_MINUTE = 60

fun voiceSeconds(name: String): Int =
	name.substringAfter("voice-", "").substringBefore('.').toIntOrNull() ?: 0

fun formatVoiceDuration(seconds: Int): String {
	val minutes = seconds / SECONDS_PER_MINUTE
	val rest = seconds % SECONDS_PER_MINUTE
	return "$minutes:${rest.toString().padStart(length = 2, padChar = '0')}"
}