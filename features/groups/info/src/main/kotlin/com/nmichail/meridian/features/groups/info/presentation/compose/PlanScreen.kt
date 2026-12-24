package com.nmichail.meridian.features.groups.info.presentation.compose

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LiveData
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.effect.LiveDataEffect
import com.nmichail.meridian.component.ui.error.MUiErrorInPlace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.groups.info.R
import com.nmichail.meridian.features.groups.info.presentation.PlanEvent
import com.nmichail.meridian.features.groups.info.presentation.PlanIntent
import com.nmichail.meridian.features.groups.info.presentation.PlanScale
import com.nmichail.meridian.features.groups.info.presentation.PlanState
import com.nmichail.meridian.shared.bots.atlassian.domain.entity.JiraIssue
import kotlinx.coroutines.flow.StateFlow

@Composable
internal fun PlanScreen(
	chatId: String,
	title: String,
	corporate: Boolean,
	state: StateFlow<PlanState>,
	event: LiveData<PlanEvent>,
	onIntent: (PlanIntent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()
	val context = LocalContext.current

	LaunchedEffect(chatId, title, corporate) {
		onIntent(PlanIntent.Load(chatId = chatId, groupTitle = title, corporate = corporate))
	}

	LiveDataEffect(event) { value ->
		when (value) {
			is PlanEvent.OpenUrl -> try {
				context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(value.url)))
			} catch (_: ActivityNotFoundException) {
			}
		}
	}

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		when (val current = uiState) {
			PlanState.Initial,
			PlanState.Loading,
			-> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

			is PlanState.Error -> MUiErrorInPlace(
				message = stringResource(current.message),
				retry = stringResource(UiR.string.error_retry),
				back = stringResource(UiR.string.error_back),
				onRetry = { onIntent(PlanIntent.Load(chatId = chatId, groupTitle = title, corporate = corporate)) },
				onBack = { onIntent(PlanIntent.Back) },
				modifier = Modifier.align(Alignment.Center),
			)

			is PlanState.Content -> PlanContent(plan = current, onIntent = onIntent)
		}
	}
}

@Composable
private fun PlanContent(
	plan: PlanState.Content,
	onIntent: (PlanIntent) -> Unit,
) {
	Box(modifier = Modifier.fillMaxSize()) {
		Column(
			modifier = Modifier
				.fillMaxSize()
				.verticalScroll(rememberScrollState()),
		) {
			PlanHeader(plan = plan, onIntent = onIntent)
			PlanToolbar(scale = plan.scale, onIntent = onIntent)
			PlanGantt(plan = plan, onIntent = onIntent)
			PlanLegend(tasks = plan.tasks)
			Spacer(modifier = Modifier.height(72.dp))
		}
		PlanJiraButton(
			onClick = { onIntent(PlanIntent.OpenEpic) },
			modifier = Modifier
				.align(Alignment.BottomCenter)
				.padding(horizontal = 16.dp, vertical = 16.dp),
		)
		plan.opened?.let { task ->
			PlanSheet(
				task = task,
				tasks = plan.tasks,
				sprint = plan.sprint,
				owner = plan.owners[task.key],
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun PlanHeader(
	plan: PlanState.Content,
	onIntent: (PlanIntent) -> Unit,
) {
	val border = palette.borderDefault
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.bar)
			.drawBehind {
				val stroke = 1.dp.toPx()
				drawLine(border, Offset(0f, size.height), Offset(size.width, size.height), stroke)
			}
			.padding(horizontal = 12.dp, vertical = 10.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		Image(
			painter = painterResource(R.drawable.ic_plan_back),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier
				.size(24.dp)
				.clickable { onIntent(PlanIntent.Back) }
				.padding(4.dp),
		)

		Column(modifier = Modifier.weight(1f)) {
			Text(
				text = stringResource(R.string.plan_title, plan.sprint),
				style = MeridianType.bodyDefault,
				color = palette.textPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)

			Text(
				text = plan.epicName,
				style = MeridianType.captionSmall,
				color = palette.textSecondary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)
		}
	}
}

@Composable
private fun PlanToolbar(
	scale: PlanScale,
	onIntent: (PlanIntent) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 16.dp, vertical = 10.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(8.dp),
	) {
		PlanChip(text = stringResource(R.string.plan_week), selected = scale == PlanScale.Week) {
			onIntent(PlanIntent.Scale(PlanScale.Week))
		}

		PlanChip(text = stringResource(R.string.plan_sprint), selected = scale == PlanScale.Sprint) {
			onIntent(PlanIntent.Scale(PlanScale.Sprint))
		}

		PlanChip(text = stringResource(R.string.plan_month), selected = scale == PlanScale.Month) {
			onIntent(PlanIntent.Scale(PlanScale.Month))
		}

		Spacer(modifier = Modifier.weight(1f))

		Text(
			text = stringResource(R.string.plan_today),
			style = MeridianType.labelOverline,
			color = palette.accentPrimary,
			modifier = Modifier
				.clip(RoundedCornerShape(14.dp))
				.background(palette.field)
				.clickable { onIntent(PlanIntent.Today) }
				.padding(horizontal = 12.dp, vertical = 7.dp),
		)
	}
}

@Composable
private fun PlanChip(
	text: String,
	selected: Boolean,
	onClick: () -> Unit,
) {
	Text(
		text = text,
		style = MeridianType.labelOverline,
		color = if (selected) palette.textOnAccent else palette.textPrimary,
		modifier = Modifier
			.clip(RoundedCornerShape(14.dp))
			.background(if (selected) palette.textPrimary else palette.field)
			.clickable(onClick = onClick)
			.padding(horizontal = 12.dp, vertical = 7.dp),
	)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanLegend(tasks: List<JiraIssue>) {
	FlowRow(
		modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
		horizontalArrangement = Arrangement.spacedBy(6.dp),
		verticalArrangement = Arrangement.spacedBy(6.dp),
	) {
		tasks.map { it.status }.distinct().filter { it.isNotBlank() }.forEach { status ->
			LegendPill(text = status, color = statusColor(status))
		}
	}
}

@Composable
private fun LegendPill(text: String, color: Color) {
	Row(
		modifier = Modifier
			.clip(RoundedCornerShape(12.dp))
			.background(palette.field)
			.padding(horizontal = 8.dp, vertical = 5.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(5.dp),
	) {
		Box(
			modifier = Modifier
				.size(6.dp)
				.clip(RoundedCornerShape(3.dp))
				.background(color),
		)

		Text(text = text, style = MeridianType.labelOverline, color = color)
	}
}

@Composable
private fun PlanJiraButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
	Row(
		modifier = modifier
			.fillMaxWidth()
			.height(48.dp)
			.clip(RoundedCornerShape(16.dp))
			.background(palette.accentButton)
			.clickable(onClick = onClick),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.Center,
	) {
		Image(
			painter = painterResource(R.drawable.ic_group_link),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textOnAccent),
			modifier = Modifier.size(22.dp),
		)

		Spacer(modifier = Modifier.width(6.dp))

		Text(
			text = stringResource(R.string.plan_open_jira),
			style = MeridianType.bodyDefault,
			color = palette.textOnAccent,
		)
	}
}