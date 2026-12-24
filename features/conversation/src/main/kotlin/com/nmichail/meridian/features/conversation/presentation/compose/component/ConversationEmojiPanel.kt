package com.nmichail.meridian.features.conversation.presentation.compose.component

import android.graphics.Color
import android.util.DisplayMetrics
import android.util.TypedValue
import android.view.ContextThemeWrapper
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.emoji2.emojipicker.EmojiPickerView
import com.nmichail.meridian.component.ui.theme.SelectedTheme
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R
import kotlin.math.roundToInt

@Suppress("MagicNumber")
@Composable
internal fun EmojiPanel(
	heightPx: Int,
	onEmoji: (String) -> Unit,
	modifier: Modifier = Modifier,
) {
	val density = LocalDensity.current
	val height = with(density) { heightPx.toDp() }
	val border = palette.borderDefault
	val pickerTheme = if (SelectedTheme.isDarkTheme()) {
		R.style.ThemeOverlay_Meridian_EmojiPicker_Dark
	} else {
		R.style.ThemeOverlay_Meridian_EmojiPicker_Light
	}
	val onPick = rememberUpdatedState(onEmoji)

	key(pickerTheme) {
		AndroidView(
			modifier = modifier
				.fillMaxWidth()
				.height(height)
				.clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
				.background(palette.bar)
				.navigationBarsPadding()
				.drawBehind {
					drawLine(
						color = border,
						start = Offset.Zero,
						end = Offset(size.width, 0f),
						strokeWidth = 1.dp.toPx(),
					)
				},
			factory = { context ->
				EmojiPickerView(ContextThemeWrapper(context, pickerTheme)).apply {
					emojiGridColumns = emojiColumns(context.resources.displayMetrics)
					layoutParams = ViewGroup.LayoutParams(
						ViewGroup.LayoutParams.MATCH_PARENT,
						ViewGroup.LayoutParams.MATCH_PARENT,
					)
					setBackgroundColor(Color.TRANSPARENT)
					setOnEmojiPickedListener { item -> onPick.value(item.emoji) }
				}
			},
			update = { picker ->
				picker.setOnEmojiPickedListener { item -> onPick.value(item.emoji) }
			},
		)
	}
}

@Suppress("MagicNumber")
private fun emojiColumns(metrics: DisplayMetrics): Int {
	val cellWidth = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 36f, metrics)
	return (metrics.widthPixels / cellWidth).roundToInt().coerceIn(7, 11)
}