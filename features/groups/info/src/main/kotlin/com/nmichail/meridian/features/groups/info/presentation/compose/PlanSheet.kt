package com.nmichail.meridian.features.groups.info.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.groups.info.R
import com.nmichail.meridian.features.groups.info.presentation.PlanIntent
import com.nmichail.meridian.features.groups.info.presentation.PlanOwner
import com.nmichail.meridian.features.groups.info.presentation.dayCount
import com.nmichail.meridian.features.groups.info.presentation.formatRange
import com.nmichail.meridian.features.groups.info.presentation.parseDay
import java.time.format.DateTimeFormatter
import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue

@Composable
internal fun PlanSheet(
	task: JiraIssue,
	tasks: List<JiraIssue>,
	sprint: String,
	owner: PlanOwner?,
	onIntent: (PlanIntent) -> Unit,
) {
	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(Color(color = 0x66000000))
			.clickable { onIntent(PlanIntent.CloseTask) },
	) {
		PlanSheetBody(
			task = task,
			tasks = tasks,
			sprint = sprint,
			owner = owner,
			onIntent = onIntent
		)
	}
}

@Composable
private fun BoxScope.PlanSheetBody(
	task: JiraIssue,
	tasks: List<JiraIssue>,
	sprint: String,
	owner: PlanOwner?,
	onIntent: (PlanIntent) -> Unit,
) {
	Column(
		modifier = Modifier
			.align(Alignment.BottomCenter)
			.fillMaxWidth()
			.clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
			.background(palette.bar)
			.clickable(enabled = false) {}
			.padding(horizontal = 16.dp, vertical = 12.dp),
		verticalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Box(
			modifier = Modifier
				.align(Alignment.CenterHorizontally)
				.width(40.dp)
				.height(4.dp)
				.clip(RoundedCornerShape(2.dp))
				.background(palette.borderStrong),
		)

		SheetStatus(task)

		Text(
			text = task.summary,
			style = MeridianType.titleSection,
			color = palette.textPrimary
		)

		SheetPerson(task = task, owner = owner)

		SheetLine(
			icon = R.drawable.ic_group_calendar,
			label = stringResource(R.string.plan_dates),
			value = dateValue(task),
		)

		SheetLine(
			icon = R.drawable.ic_group_calendar,
			label = stringResource(R.string.plan_sprint_label),
			value = sprintValue(task, sprint),
		)

		SheetLine(
			icon = R.drawable.ic_group_link,
			label = stringResource(R.string.plan_blocked_by),
			value = blockedValue(task, tasks),
		)

		SheetButton(
			text = stringResource(R.string.plan_open_task),
			dark = true,
			onClick = { onIntent(PlanIntent.OpenIssue(task.url)) },
		)

		SheetButton(
			text = stringResource(R.string.plan_discuss),
			dark = false,
			onClick = {
				onIntent(PlanIntent.Discuss)
			},
		)
	}
}

@Composable
private fun SheetStatus(task: JiraIssue) {
	Row(
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		Text(
			text = planKey(task.key),
			style = MeridianType.captionDefault,
			color = palette.textSecondary
		)

		Text(
			text = task.status,
			style = MeridianType.labelOverline,
			color = statusColor(task.status),
			modifier = Modifier
				.clip(RoundedCornerShape(10.dp))
				.background(palette.field)
				.padding(horizontal = 10.dp, vertical = 4.dp),
		)
	}
}

@Composable
private fun SheetPerson(task: JiraIssue, owner: PlanOwner?) {
	Row(
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		PlanFace(task = task, owner = owner)

		Column {
			Text(
				text = stringResource(R.string.plan_assignee),
				style = MeridianType.captionSmall,
				color = palette.textSecondary
			)

			Text(
				text = owner?.name?.ifBlank {
					task.assignee
				}.orEmpty().ifBlank {
					task.assignee
				}.ifBlank {
					stringResource(R.string.plan_unassigned)
				},
				style = MeridianType.bodyDefault,
				color = palette.textPrimary,
			)
		}
	}
}

@Composable
private fun SheetLine(icon: Int, label: String, value: String) {
	Row(
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		Image(
			painter = painterResource(icon),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier.size(22.dp),
		)
		Column {
			Text(
				text = label,
				style = MeridianType.captionSmall,
				color = palette.textSecondary
			)

			Text(
				text = value,
				style = MeridianType.bodyDefault,
				color = palette.textPrimary
			)
		}
	}
}

@Composable
private fun SheetButton(text: String, dark: Boolean, onClick: () -> Unit) {
	Box(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(16.dp))
			.background(if (dark) palette.textPrimary else palette.field)
			.clickable(onClick = onClick)
			.padding(vertical = 15.dp),
		contentAlignment = Alignment.Center,
	) {
		Text(
			text = text,
			style = MeridianType.bodyName,
			color = if (dark) palette.bar else palette.textPrimary,
		)
	}
}

@Composable
private fun dateValue(task: JiraIssue): String {
	val range = formatRange(task)
	val days = dayCount(task)
	if (range.isBlank()) {
		return stringResource(R.string.plan_no_dates)
	}

	return if (days > 0) stringResource(R.string.plan_days, range, days) else range
}

private fun sprintValue(task: JiraIssue, sprint: String): String {
	val name = task.sprint.ifBlank { sprint }
	val start = parseDay(task.sprintStart)
	val end = parseDay(task.sprintEnd)
	if (name.isBlank() || start == null || end == null) {
		return name
	}

	val month = end.format(DateTimeFormatter.ofPattern("MMMM"))
	return "$name ${start.dayOfMonth}–${end.dayOfMonth} $month"
}

private fun blockedValue(task: JiraIssue, tasks: List<JiraIssue>): String {
	if (task.blockedBy.isEmpty()) {
		return "—"
	}
	return task.blockedBy.joinToString { key ->
		val blocked = tasks.firstOrNull { it.key == key }
		if (blocked == null) planKey(key) else "${planKey(key)} ${blocked.summary}"
	}
}