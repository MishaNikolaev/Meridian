package com.nmichail.meridian.component.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nmichail.meridian.component.ui.R
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

internal val calendarLocale: Locale = Locale.forLanguageTag("ru")
private val monthFormat = DateTimeFormatter.ofPattern("LLLL yyyy", calendarLocale)
private val dayFormat = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(calendarLocale)

internal fun YearMonth.calendarTitle(): String = format(monthFormat).replaceFirstChar { it.titlecase(calendarLocale) }

internal fun LocalDate.calendarLabel(): String = format(dayFormat)

@Composable
internal fun MUiCalendarDialog(
	selected: LocalDate,
	today: LocalDate,
	initialMonth: YearMonth,
	onDismiss: () -> Unit,
	onSelect: (LocalDate) -> Unit,
) {
	val firstMonth = YearMonth.from(today)
	var month by rememberSaveable { mutableStateOf(maxOf(initialMonth, firstMonth)) }

	Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
		Surface(
			modifier = Modifier
				.padding(
					horizontal = 16.dp,
					vertical = 12.dp
				)
				.widthIn(max = 480.dp)
				.fillMaxWidth(),
			shape = RoundedCornerShape(24.dp),
			color = palette.surface,
		) {
			Column(
				modifier = Modifier
					.verticalScroll(rememberScrollState())
					.padding(
						horizontal = 12.dp,
						vertical = 8.dp
					),
				verticalArrangement = Arrangement.spacedBy(4.dp),
			) {
				Row(verticalAlignment = Alignment.CenterVertically) {
					Text(
						text = month.calendarTitle(),
						style = MeridianType.titleCard,
						color = palette.textPrimary,
						modifier = Modifier
							.weight(1f)
							.padding(start = 4.dp),
					)
					CalendarArrow(previous = true, enabled = month > firstMonth) {
						month = month.minusMonths(1)
					}

					CalendarArrow(previous = false, enabled = true) {
						month = month.plusMonths(1)
					}
				}

				CalendarWeekdays()
				CalendarGrid(month, selected, today, onSelect)

				TextButton(
					onClick = onDismiss,
					colors = ButtonDefaults.textButtonColors(contentColor = palette.textPrimary),
					modifier = Modifier.align(Alignment.End),
				) {
					Text(stringResource(R.string.calendar_close), style = MeridianType.bodySmall)
				}
			}
		}
	}
}

@Composable
private fun CalendarArrow(previous: Boolean, enabled: Boolean, onClick: () -> Unit) {
	IconButton(
		onClick = onClick,
		enabled = enabled,
		modifier = Modifier.size(48.dp)
	) {
		Icon(
			painter = painterResource(R.drawable.ic_chevron_right),
			contentDescription = stringResource(
				if (previous) R.string.calendar_previous_month else R.string.calendar_next_month,
			),
			tint = if (enabled) palette.textPrimary else palette.textSecondary.copy(alpha = 0.45f),
			modifier = Modifier
				.size(30.dp)
				.scale(scaleX = if (previous) -1f else 1f, scaleY = 1f),
		)
	}
}

@Composable
private fun CalendarWeekdays() {
	Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
		DayOfWeek.entries.forEach { weekday ->
			Text(
				text = weekday.getDisplayName(TextStyle.SHORT, calendarLocale),
				style = MeridianType.captionSmall,
				color = palette.textSecondary,
				textAlign = TextAlign.Center,
				modifier = Modifier.weight(1f),
			)
		}
	}
}

@Composable
private fun CalendarGrid(
	month: YearMonth,
	selected: LocalDate,
	today: LocalDate,
	onSelect: (LocalDate) -> Unit,
) {
	val firstColumn = month.atDay(1).dayOfWeek.value - DayOfWeek.MONDAY.value
	val days = month.lengthOfMonth()
	val daysPerWeek = DayOfWeek.entries.size
	val weeks = (firstColumn + days + daysPerWeek - 1) / daysPerWeek
	Column(modifier = Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
		repeat(weeks) { week ->
			Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
				repeat(daysPerWeek) { column ->
					val day = week * daysPerWeek + column - firstColumn + 1
					Box(
						modifier = Modifier
							.weight(1f)
							.height(44.dp), contentAlignment = Alignment.Center
					) {
						if (day in 1..days) {
							val date = month.atDay(day)
							CalendarDay(date, selected, today) {
								onSelect(date)
							}
						}
					}
				}
			}
		}
	}
}

@Composable
private fun CalendarDay(
	date: LocalDate,
	selectedDate: LocalDate,
	today: LocalDate,
	onClick: () -> Unit,
) {
	val selected = date == selectedDate
	val past = date < today
	val decoration = when {
		selected      -> Modifier.background(palette.textPrimary, CircleShape)
		date == today -> Modifier.border(1.dp, palette.textPrimary, CircleShape)
		else          -> Modifier
	}
	val textColor = when {
		selected -> palette.surface
		past     -> palette.textSecondary.copy(alpha = 0.45f)
		else     -> palette.textPrimary
	}
	Box(
		modifier = Modifier
			.size(36.dp)
			.clip(CircleShape)
			.then(decoration)
			.selectable(
				selected = selected,
				enabled = !past,
				role = Role.RadioButton,
				onClick = onClick
			)
			.semantics { contentDescription = date.calendarLabel() },
		contentAlignment = Alignment.Center,
	) {
		Text(
			text = date.dayOfMonth.toString(),
			style = MeridianType.bodySmall,
			color = textColor
		)
	}
}