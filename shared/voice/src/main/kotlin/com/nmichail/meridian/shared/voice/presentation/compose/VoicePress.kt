package com.nmichail.meridian.shared.voice.presentation.compose

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.SystemClock
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.nmichail.meridian.shared.voice.presentation.VoiceCapture

@Suppress("MagicNumber")
internal suspend fun AwaitPointerEventScope.recordHold(
	context: Context,
	capture: VoiceCapture,
	ask: () -> Unit,
	onRecording: (Boolean) -> Unit,
	onLevel: (Float) -> Unit,
	onVoice: (ByteArray, Int) -> Unit,
): Boolean {
	awaitFirstDown(requireUnconsumed = false)
	val allowed = ContextCompat.checkSelfPermission(
		context,
		Manifest.permission.RECORD_AUDIO,
	) == PackageManager.PERMISSION_GRANTED
	if (!allowed) {
		ask()
		return false
	}
	if (!capture.start()) {
		return false
	}
	onRecording(true)
	val began = SystemClock.elapsedRealtime()
	val cancel = dragCancel()
	val held = SystemClock.elapsedRealtime() - began
	if (cancel) {
		capture.cancel()
		onRecording(false)
		onLevel(0f)
		return false
	}
	if (held < 400L) {
		return true
	}
	sendCaptured(capture = capture, onVoice = onVoice)
	onRecording(false)
	onLevel(0f)
	return false
}

internal fun sendCaptured(
	capture: VoiceCapture,
	onVoice: (ByteArray, Int) -> Unit,
) {
	val length = capture.seconds().coerceAtLeast(1)
	val bytes = capture.finish()
	if (bytes != null) {
		onVoice(bytes, length)
	}
}

internal suspend fun AwaitPointerEventScope.tapSend(onSend: () -> Unit) {
	val down = awaitFirstDown(requireUnconsumed = false)
	down.consume()
	var held = true
	while (held) {
		val change = awaitPointerEvent().changes.firstOrNull { item -> item.id == down.id }
		held = change != null && change.pressed
	}
	onSend()
}

@Suppress("MagicNumber")
private suspend fun AwaitPointerEventScope.dragCancel(): Boolean {
	val down = currentEvent.changes.first()
	var cancel = false
	var held = true
	while (held) {
		val change = awaitPointerEvent().changes.firstOrNull { item -> item.id == down.id }
		held = change != null && change.pressed
		if (change != null && change.pressed && change.position.x - down.position.x < -72.dp.toPx()) {
			cancel = true
		}
		change?.consume()
	}
	return cancel
}
