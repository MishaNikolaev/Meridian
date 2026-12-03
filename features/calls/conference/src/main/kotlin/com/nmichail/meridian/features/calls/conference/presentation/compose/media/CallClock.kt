package com.nmichail.meridian.features.calls.conference.presentation.compose.media

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.delay

@Composable
fun rememberLiveSeconds(connectedAt: Long?): Int {
	fun elapsed(): Int = connectedAt?.let { start ->
		TimeUnit.MILLISECONDS.toSeconds(SystemClock.elapsedRealtime() - start).toInt()
	} ?: 0

	var seconds by remember(connectedAt) {
		mutableIntStateOf(elapsed())
	}

	LaunchedEffect(connectedAt) {
		if (connectedAt == null) {
			return@LaunchedEffect
		}

		while (true) {
			delay(timeMillis = 1000)
			seconds = elapsed()
		}
	}
	return seconds
}

@Suppress("MagicNumber")
fun callTime(seconds: Int): String {
	val minutes = seconds / 60
	val rest = seconds % 60
	return "%d:%02d".format(minutes, rest)
}