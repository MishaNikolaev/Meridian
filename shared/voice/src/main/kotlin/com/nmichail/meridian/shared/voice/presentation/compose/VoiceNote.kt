package com.nmichail.meridian.shared.voice.presentation.compose

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.playback.MediaPlayback
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.shared.voice.R

val LocalVoiceText = staticCompositionLocalOf { emptyMap<String, String>() }

val LocalVoiceReading = staticCompositionLocalOf { emptySet<String>() }

@Composable
@Suppress("MagicNumber")
fun VoiceNote(
	name: String,
	fileId: String,
	loudness: List<Float>,
	onPlay: () -> Unit,
	onRead: () -> Unit,
) {
	val context = LocalContext.current
	val phase by MediaPlayback.phase.collectAsStateWithLifecycle()
	val active = phase.id == fileId && fileId.isNotEmpty()
	val playing = active && phase.playing
	val text = LocalVoiceText.current[fileId]
	val reading = fileId in LocalVoiceReading.current
	Column(
		verticalArrangement = Arrangement.spacedBy(6.dp),
		modifier = Modifier
			.fillMaxWidth()
			.widthIn(min = 220.dp)
			.padding(bottom = if (text != null) 28.dp else 14.dp),
	) {
		Row(
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(8.dp),
			modifier = Modifier.fillMaxWidth(),
		) {
			PlayMark(playing = playing) {
				when {
					playing -> MediaPlayback.pause(context)
					active -> MediaPlayback.resume(context)
					else -> onPlay()
				}
			}
			Waveform(
				position = if (active) phase.position else 0,
				length = voiceSeconds(name),
				levels = loudness,
				modifier = Modifier.weight(1f),
			)
			ReadMark(open = text != null, reading = reading, onRead = onRead)
		}
		Row(
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(6.dp),
			modifier = Modifier.padding(start = 50.dp),
		) {
			val seconds = if (active) phase.position / MILLI else voiceSeconds(name)
			Text(text = clock(seconds = seconds, minute = 60), style = MeridianType.captionSmall, color = palette.voice)
			if (fileId !in phase.listenedId) {
				Box(
					modifier = Modifier
						.size(6.dp)
						.clip(CircleShape)
						.background(palette.voice),
				)
			}
		}
		if (text != null) {
			Transcript(text)
		}
	}
}

@Composable
private fun Transcript(text: String) {
	Text(
		text = text.ifBlank { stringResource(R.string.voice_miss) },
		style = MeridianType.bodySmall,
		color = palette.textPrimary,
		modifier = Modifier.padding(end = 72.dp),
	)
}

@Composable
@Suppress("MagicNumber")
private fun Waveform(position: Int, length: Int, levels: List<Float>, modifier: Modifier) {
	val target = if (length > 0) (position.toFloat() / (length * MILLI)).coerceIn(0f, 1f) else 0f
	val progress by animateFloatAsState(
		targetValue = target,
		animationSpec = if (target > 0f) tween(durationMillis = 250, easing = LinearEasing) else snap(),
	)
	val played = palette.voice
	val ahead = palette.voiceMuted
	Canvas(
		modifier = modifier.height(28.dp),
	) {
		val bar = 3.dp.toPx()
		val gap = 2.dp.toPx()
		val count = ((size.width + gap) / (bar + gap)).toInt().coerceAtLeast(1)
		fun bars(color: Color) {
			repeat(count) { index ->
				val height = size.height * levels.level(index, count)
				drawRoundRect(
					color = color,
					topLeft = Offset(x = index * (bar + gap), y = (size.height - height) / 2f),
					size = Size(width = bar, height = height),
					cornerRadius = CornerRadius(bar / 2f),
				)
			}
		}
		if (progress <= 0f) {
			bars(played)
		} else {
			bars(ahead)
			clipRect(right = size.width * progress) {
				bars(played)
			}
		}
	}
}

@Composable
@Suppress("MagicNumber")
private fun PlayMark(playing: Boolean, onPlay: () -> Unit) {
	Box(
		modifier = Modifier
			.size(42.dp)
			.clip(CircleShape)
			.pointerInput(onPlay) {
				awaitEachGesture {
					val down = awaitFirstDown(pass = PointerEventPass.Initial)
					val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
					if (up != null) {
						down.consume()
						up.consume()
						onPlay()
					}
				}
			},
		contentAlignment = Alignment.Center,
	) {
		val fill = palette.voice
		val mark = palette.textOnAccent
		Canvas(modifier = Modifier.size(42.dp)) {
			drawCircle(color = fill)
			if (playing) {
				val top = size.height * 0.3f
				val height = size.height * 0.4f
				val thick = size.width * 0.1f
				drawRect(mark, Offset(size.width * 0.36f, top), Size(thick, height))
				drawRect(mark, Offset(size.width * 0.56f, top), Size(thick, height))
			} else {
				val path = Path().apply {
					moveTo(size.width * 0.4f, size.height * 0.3f)
					lineTo(size.width * 0.72f, size.height * 0.5f)
					lineTo(size.width * 0.4f, size.height * 0.7f)
					close()
				}
				drawPath(path, mark)
			}
		}
	}
}

@Composable
@Suppress("MagicNumber")
private fun ReadMark(open: Boolean, reading: Boolean, onRead: () -> Unit) {
	val label = stringResource(
		when {
			reading -> R.string.voice_reading
			open -> R.string.voice_hide
			else -> R.string.voice_read
		},
	)
	Box(
		modifier = Modifier
			.clip(RoundedCornerShape(8.dp))
			.background(palette.voiceSoft)
			.semantics { contentDescription = label }
			.pointerInput(onRead, reading) {
				awaitEachGesture {
					val down = awaitFirstDown(pass = PointerEventPass.Initial)
					val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
					if (up != null) {
						down.consume()
						up.consume()
						if (!reading) onRead()
					}
				}
			}
			.padding(horizontal = 9.dp, vertical = 4.dp),
		contentAlignment = Alignment.Center,
	) {
		when {
			reading -> CircularProgressIndicator(
				modifier = Modifier.size(16.dp),
				color = palette.voice,
				strokeWidth = 2.dp,
			)
			open -> HideMark()
			else -> Text(
				text = "Aa",
				style = MeridianType.bodyDefault.copy(fontWeight = FontWeight.Bold, lineHeight = 16.sp),
				color = palette.voice,
			)
		}
	}
}

@Composable
@Suppress("MagicNumber")
private fun HideMark() {
	val color = palette.voice
	Canvas(modifier = Modifier.size(16.dp)) {
		val path = Path().apply {
			moveTo(size.width * 0.18f, size.height * 0.62f)
			lineTo(size.width * 0.5f, size.height * 0.34f)
			lineTo(size.width * 0.82f, size.height * 0.62f)
		}
		drawPath(
			path = path,
			color = color,
			style = Stroke(
				width = 1.75.dp.toPx(),
				cap = StrokeCap.Round,
				join = StrokeJoin.Round,
			),
		)
	}
}

private fun List<Float>.level(index: Int, count: Int): Float {
	if (isEmpty() || count <= 0) {
		return QUIET
	}
	val at = index * size / count
	val value = this[at.coerceIn(0, lastIndex)]
	return QUIET + (1f - QUIET) * value
}

private const val MILLI = 1000
private const val QUIET = 0.2f

private fun voiceSeconds(name: String): Int =
	name.substringAfter("voice-", "").substringBefore('.').toIntOrNull() ?: 0

private fun clock(seconds: Int, minute: Int): String {
	val minutes = seconds / minute
	val rest = seconds % minute
	return "$minutes:${rest.toString().padStart(length = 2, padChar = '0')}"
}
