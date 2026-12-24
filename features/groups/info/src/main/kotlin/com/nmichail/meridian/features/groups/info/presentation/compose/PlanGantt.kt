package com.nmichail.meridian.features.groups.info.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.format.TextStyle
import java.util.Locale
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.groups.info.R
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.features.groups.info.presentation.PlanIntent
import com.nmichail.meridian.features.groups.info.presentation.PlanOwner
import com.nmichail.meridian.features.groups.info.presentation.PlanScale
import com.nmichail.meridian.features.groups.info.presentation.PlanState
import com.nmichail.meridian.features.groups.info.presentation.planDays
import com.nmichail.meridian.features.groups.info.presentation.taskEnd
import com.nmichail.meridian.features.groups.info.presentation.taskStart
import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
internal fun PlanGantt(
	plan: PlanState.Content,
	onIntent: (PlanIntent) -> Unit,
) {
	val today = LocalDate.now()
	val days = planDays(plan.tasks, plan.scale, today)
	val dayWidth = when (plan.scale) {
		PlanScale.Week -> 36.dp
		PlanScale.Sprint -> 22.dp
		PlanScale.Month -> 16.dp
	}
	val scroll = rememberScrollState()
	LaunchedEffect(plan.focusToday, plan.scale) {
		if (plan.focusToday == 0) {
			scroll.scrollTo(0)
			return@LaunchedEffect
		}

		val index = days.indexOf(today).coerceAtLeast(0)
		scroll.animateScrollTo((index * dayWidth.value).toInt())
	}

	Row(modifier = Modifier.fillMaxWidth()) {
		Column(modifier = Modifier.width(180.dp)) {
			PlanMonth(days = days)
			plan.tasks.forEach { task ->
				PlanLabel(task = task, onIntent = onIntent)
			}
		}
		Column(
			modifier = Modifier
				.weight(1f)
				.horizontalScroll(scroll),
		) {
			PlanDays(days = days, today = today, dayWidth = dayWidth)
			plan.tasks.forEach { task ->
				PlanBarRow(
					task = task,
					owner = plan.owners[task.key],
					days = days,
					dayWidth = dayWidth,
					today = today,
					onIntent = onIntent,
				)
			}
		}
	}
}

@Composable
private fun PlanMonth(days: List<LocalDate>) {
	val month = days.firstOrNull()?.format(DateTimeFormatter.ofPattern("LLLL yyyy")).orEmpty()
	Box(
		modifier = Modifier
			.height(52.dp)
			.fillMaxWidth()
			.padding(start = 8.dp, top = 4.dp),
	) {
		Text(
			text = month.replaceFirstChar { it.titlecase() },
			style = MeridianType.labelBadge,
			color = palette.textPrimary,
			maxLines = 2,
		)
	}
}

@Composable
private fun PlanDays(
	days: List<LocalDate>,
	today: LocalDate,
	dayWidth: Dp,
) {
	Column(modifier = Modifier.height(52.dp)) {
		Box(modifier = Modifier.height(18.dp))
		Row {
			days.forEach { day ->
				Column(
					modifier = Modifier.width(dayWidth),
					horizontalAlignment = Alignment.CenterHorizontally,
				) {
					Text(
						text = weekday(day),
						style = MeridianType.chatMeta,
						color = palette.textSecondary,
					)

					Text(
						text = day.dayOfMonth.toString(),
						style = MeridianType.chatMeta,
						color = if (day == today) palette.accentPrimary else palette.textPrimary,
					)

					if (day == today) {
						Box(
							modifier = Modifier
								.padding(top = 2.dp)
								.size(4.dp)
								.clip(CircleShape)
								.background(palette.accentPrimary),
						)
					}
				}
			}
		}
	}
}

@Composable
private fun PlanLabel(task: JiraIssue, onIntent: (PlanIntent) -> Unit) {
	Column(
		modifier = Modifier
			.height(64.dp)
			.fillMaxWidth()
			.clickable { onIntent(PlanIntent.OpenTask(task.key)) }
			.padding(start = 12.dp, end = 8.dp, top = 6.dp),
	) {
		Row(verticalAlignment = Alignment.CenterVertically) {
			Box(
				modifier = Modifier
					.size(8.dp)
					.clip(CircleShape)
					.background(statusColor(task.status)),
			)

			Text(
				text = planKey(task.key),
				style = MeridianType.labelBadge,
				color = palette.textSecondary,
				modifier = Modifier.padding(start = 6.dp),
			)
		}

		Text(
			text = task.summary,
			style = MeridianType.captionSmall,
			color = palette.textPrimary,
			maxLines = 2,
			overflow = TextOverflow.Ellipsis,
		)
	}
}

@Composable
private fun PlanBarRow(
	task: JiraIssue,
	owner: PlanOwner?,
	days: List<LocalDate>,
	dayWidth: Dp,
	today: LocalDate,
	onIntent: (PlanIntent) -> Unit,
) {
	val start = days.firstOrNull() ?: today
	val from = taskStart(task, start)
	val to = taskEnd(task, start)
	val left = days.indexOfFirst { !it.isBefore(from) }.coerceAtLeast(0)
	val right = days.indexOfLast { !it.isAfter(to) }.coerceAtLeast(left)
	val width = dayWidth * (right - left + 1)
	val line = palette.borderDefault
	val todayLine = palette.borderStrong
	Box(
		modifier = Modifier
			.width(dayWidth * days.size)
			.height(64.dp)
			.drawBehind {
				drawLine(line, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx())
				val todayIndex = days.indexOf(today)
				if (todayIndex >= 0) {
					val x = dayWidth.toPx() * todayIndex + dayWidth.toPx() / 2f
					drawLine(todayLine, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
				}
			},
	) {
		Row(
			modifier = Modifier
				.offset(x = dayWidth * left)
				.width(width)
				.height(24.dp)
				.align(Alignment.CenterStart)
				.clip(RoundedCornerShape(8.dp))
				.background(statusColor(task.status))
				.clickable { onIntent(PlanIntent.OpenTask(task.key)) }
				.padding(start = 2.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			PlanFace(task = task, owner = owner)
		}
	}
}

@Composable
internal fun PlanFace(task: JiraIssue, owner: PlanOwner?) {
	val name = owner?.name?.ifBlank { task.assignee } ?: task.assignee
	PhotoFace(
		name = name.ifBlank { stringResource(R.string.plan_unassigned) },
		size = 20.dp,
		photoId = owner?.photoId.orEmpty(),
		photoUri = owner?.photoUri.orEmpty(),
	)
}

@Composable
internal fun statusColor(status: String): Color = when {
	status.contains("Готово", ignoreCase = true) || status.contains("Done", ignoreCase = true) -> palette.statusSuccess
	status.contains("провер", ignoreCase = true) || status.contains("Review", ignoreCase = true) -> palette.accentExternal
	status.contains("работе", ignoreCase = true) || status.contains("Testing", ignoreCase = true) || status.contains("Тестир", ignoreCase = true) -> palette.accentPrimary
	else -> palette.textTertiary
}

internal fun planKey(key: String): String {
	val number = key.substringAfter("-", "")
	if (number.isEmpty()) {
		return key
	}
	return "${key.substringBefore("-")}-${number.padStart(length = 4, padChar = '0')}"
}

private fun weekday(day: LocalDate): String =
	day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("ru")).take(1).uppercase()