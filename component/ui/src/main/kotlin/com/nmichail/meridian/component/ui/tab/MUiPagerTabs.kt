package com.nmichail.meridian.component.ui.tab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.nmichail.meridian.component.ui.tab.model.MUiTabModel
import com.nmichail.meridian.component.ui.theme.palette

@Composable
fun MUiPagerTabs(
	labels: List<String>,
	position: Float,
	selected: Int,
	onSelect: (Int) -> Unit,
	modifier: Modifier = Modifier,
) {
	val border = palette.borderDefault
	Layout(
		modifier = modifier
			.fillMaxWidth()
			.padding(top = 5.dp)
			.drawBehind {
				val stroke = 1.dp.toPx()
				drawLine(
					color = border,
					start = Offset(x = 0f, y = size.height),
					end = Offset(x = size.width, y = size.height),
					strokeWidth = stroke,
				)
			}
			.padding(horizontal = 6.dp),
		content = {
			labels.forEachIndexed { index, label ->
				MUiTab(
					model = MUiTabModel(
						label = label,
						selected = index == selected,
					),
					indicator = false,
					onClick = { onSelect(index) },
				)
			}
			Box(
				modifier = Modifier
					.height(3.dp)
					.clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
					.background(palette.textPrimary),
			)
		},
	) { measurables, constraints ->
		placePagerTabs(measurables, constraints, position)
	}
}

private fun MeasureScope.placePagerTabs(
	measurables: List<Measurable>,
	constraints: Constraints,
	position: Float,
): MeasureResult {
	val gap = 10.dp.roundToPx()
	val inset = 10.dp.roundToPx()
	val barHeight = 3.dp.roundToPx()
	val below = 5.dp.roundToPx()
	val loose = constraints.copy(minWidth = 0, minHeight = 0, maxWidth = Constraints.Infinity)
	val tabs = measurables.dropLast(1).map { measurable -> measurable.measure(loose) }
	val lefts = IntArray(tabs.size)
	var cursor = 0
	tabs.forEachIndexed { index, tab ->
		lefts[index] = cursor
		cursor += tab.width + gap
	}
	val span = position.coerceIn(0f, tabs.lastIndex.toFloat())
	val index = span.toInt().coerceIn(0, tabs.lastIndex)
	val next = (index + 1).coerceAtMost(tabs.lastIndex)
	val fraction = span - index
	val barLeft = lerp(lefts[index] + inset, lefts[next] + inset, fraction)
	val barWidth = lerp(tabs[index].width - inset * 2, tabs[next].width - inset * 2, fraction)
	val bar = measurables.last().measure(Constraints.fixed(barWidth.coerceAtLeast(0), barHeight))
	val height = tabs.maxOf { tab -> tab.height }
	return layout(constraints.maxWidth, height) {
		tabs.forEachIndexed { tabIndex, tab -> tab.place(lefts[tabIndex], 0) }
		bar.place(barLeft, height - below - barHeight)
	}
}