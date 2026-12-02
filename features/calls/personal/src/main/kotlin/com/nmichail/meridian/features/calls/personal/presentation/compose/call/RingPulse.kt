package com.nmichail.meridian.features.calls.personal.presentation.compose.call

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.palette

@Suppress("MagicNumber")
@Composable
internal fun RingPulse(modifier: Modifier = Modifier) {
	val transition = rememberInfiniteTransition(label = "ring-pulse")
	val outerScale by transition.animateFloat(
		initialValue = 1f,
		targetValue = 1.06f,
		animationSpec = infiniteRepeatable(
			animation = tween(
				durationMillis = 1600,
				easing = FastOutSlowInEasing
			),
			repeatMode = RepeatMode.Reverse,
		),
		label = "outer",
	)
	val innerScale by transition.animateFloat(
		initialValue = 1f,
		targetValue = 1.04f,
		animationSpec = infiniteRepeatable(
			animation = tween(
				durationMillis = 1600,
				delayMillis = 200,
				easing = FastOutSlowInEasing
			),
			repeatMode = RepeatMode.Reverse,
		),
		label = "inner",
	)
	Box(modifier = modifier.size(232.dp), contentAlignment = Alignment.Center) {
		PulseDisk(size = 232.dp, alpha = 0.07f, scale = outerScale)
		PulseDisk(size = 192.dp, alpha = 0.12f, scale = innerScale)
	}
}

@Composable
private fun PulseDisk(size: Dp, alpha: Float, scale: Float) {
	Box(
		modifier = Modifier
			.size(size)
			.scale(scale)
			.clip(CircleShape)
			.background(palette.accentPrimary.copy(alpha = alpha)),
	)
}