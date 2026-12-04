package com.nmichail.meridian.component.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.R
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.launch

@Composable
fun MUiCalendarWeek(selected: LocalDate, today: LocalDate, enabled: Boolean, onSelect: (LocalDate) -> Unit) {
	val firstMonday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
	val selectedPage = ChronoUnit.WEEKS.between(firstMonday, maxOf(today, selected)).toInt()
	val pager = rememberPagerState(initialPage = selectedPage, pageCount = { Int.MAX_VALUE })
	val scope = rememberCoroutineScope()
	var dialogMonth by rememberSaveable { mutableStateOf<YearMonth?>(null) }
	val visibleMonday = firstMonday.plusWeeks(pager.currentPage.toLong())
	val month = YearMonth.from(if (pager.currentPage == selectedPage) selected else visibleMonday)

	LaunchedEffect(selectedPage) { pager.scrollToPage(selectedPage) }

	Surface(shape = RoundedCornerShape(20.dp), color = palette.surface) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.padding(8.dp)
		) {
			WeekCalendarHeader(month, enabled) { dialogMonth = month }
			HorizontalPager(state = pager, modifier = Modifier.fillMaxWidth()) { page ->
				val monday = firstMonday.plusWeeks(page.toLong())
				CalendarWeekRow(monday, selected, today, enabled) { date ->
					if (date == selected) {
						dialogMonth = YearMonth.from(date)
					} else {
						onSelect(date)
					}
				}
			}
		}
	}

	dialogMonth?.let { initialMonth ->
		MUiCalendarDialog(
			selected = selected,
			today = today,
			initialMonth = initialMonth,
			onDismiss = { dialogMonth = null },
			onSelect = { date ->
				dialogMonth = null
				onSelect(date)
				val page = ChronoUnit.WEEKS.between(firstMonday, date).toInt()
				scope.launch { pager.scrollToPage(page) }
			},
		)
	}
}

@Composable
private fun WeekCalendarHeader(month: YearMonth, enabled: Boolean, onOpen: () -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.heightIn(min = 48.dp)
			.clip(RoundedCornerShape(12.dp))
			.clickable(enabled = enabled, role = Role.Button, onClick = onOpen)
			.padding(horizontal = 8.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.SpaceBetween,
	) {
		Text(text = month.calendarTitle(), style = MeridianType.titleCard, color = palette.textPrimary)
		Icon(
			painter = painterResource(R.drawable.ic_calendar),
			contentDescription = stringResource(R.string.calendar_open),
			tint = palette.textPrimary,
			modifier = Modifier.size(24.dp),
		)
	}
}

@Composable
private fun CalendarWeekRow(
	monday: LocalDate,
	selected: LocalDate,
	today: LocalDate,
	enabled: Boolean,
	onSelect: (LocalDate) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.selectableGroup(),
		horizontalArrangement = Arrangement.spacedBy(4.dp),
	) {
		DayOfWeek.entries.forEach { weekday ->
			val date = monday.plusDays(weekday.ordinal.toLong())
			WeekDay(date, selected, today, enabled, Modifier.weight(1f)) { onSelect(date) }
		}
	}
}

@Composable
private fun WeekDay(
	date: LocalDate,
	selectedDate: LocalDate,
	today: LocalDate,
	enabled: Boolean,
	modifier: Modifier,
	onClick: () -> Unit,
) {
	val selected = date == selectedDate
	val shape = RoundedCornerShape(10.dp)
	val decoration = when {
		selected      -> Modifier.background(palette.textPrimary)
		date == today -> Modifier.border(1.dp, palette.textPrimary, shape)
		else          -> Modifier
	}
	val textColor = when {
		selected     -> palette.surface
		date < today -> palette.textSecondary.copy(alpha = 0.45f)
		else         -> palette.textPrimary
	}
	Column(
		modifier = modifier
			.heightIn(min = 54.dp)
			.clip(shape)
			.then(decoration)
			.selectable(
				selected = selected,
				enabled = enabled && date >= today,
				role = Role.RadioButton,
				onClick = onClick
			)
			.semantics { contentDescription = date.calendarLabel() },
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.Center,
	) {
		Text(
			date.dayOfMonth.toString(),
			style = MeridianType.bodyName,
			color = textColor
		)

		Text(
			date.dayOfWeek.getDisplayName(TextStyle.SHORT, calendarLocale),
			style = MeridianType.captionSmall,
			color = textColor
		)
	}
}