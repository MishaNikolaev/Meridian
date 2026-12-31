package com.nmichail.meridian.features.groups.plan.presentation.compose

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.error.MUiErrorInPlace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.groups.plan.R
import com.nmichail.meridian.features.groups.plan.presentation.PlanScale
import com.nmichail.meridian.features.groups.plan.presentation.PlanStore
import kotlinx.coroutines.flow.StateFlow

@Composable
internal fun PlanScreen(
	state: StateFlow<PlanStore.State>,
	onIntent: (PlanStore.Intent) -> Unit,
) {
	val uiState by state.collectAsStateWithLifecycle()

	when (val current = uiState) {
		PlanStore.State.Initial    -> return

		PlanStore.State.Loading    -> PlanLoading()

		is PlanStore.State.Error   -> PlanError(
			state = current,
			onIntent = onIntent,
		)

		is PlanStore.State.Content -> PlanContent(
			state = current,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun PlanLoading() {
	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
		contentAlignment = Alignment.Center,
	) {
		CircularProgressIndicator()
	}
}

@Composable
private fun PlanError(
	state: PlanStore.State.Error,
	onIntent: (PlanStore.Intent) -> Unit,
) {
	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		MUiErrorInPlace(
			message = stringResource(state.message),
			retry = stringResource(UiR.string.error_retry),
			back = stringResource(UiR.string.error_back),
			onRetry = {
				onIntent(
					PlanStore.Intent.Load(
						chatId = state.chatId,
						groupTitle = state.groupTitle,
						corporate = state.corporate,
					),
				)
			},
			onBack = {
				onIntent(PlanStore.Intent.Back)
			},
			modifier = Modifier.align(Alignment.Center),
		)
	}
}

@Composable
private fun PlanContent(
	state: PlanStore.State.Content,
	onIntent: (PlanStore.Intent) -> Unit,
) {
	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		Column(
			modifier = Modifier
				.fillMaxSize()
				.verticalScroll(rememberScrollState()),
		) {
			PlanHeader(
				state = state,
				onIntent = onIntent,
			)
			PlanToolbar(
				state = state,
				onIntent = onIntent,
			)
			PlanGantt(
				state = state,
				onIntent = onIntent,
			)
			PlanLegend(state = state)
			Spacer(modifier = Modifier.height(72.dp))
		}
		PlanJiraButton(
			onClick = {
				onIntent(PlanStore.Intent.OpenEpic)
			},
			modifier = Modifier
				.align(Alignment.BottomCenter)
				.padding(horizontal = 16.dp, vertical = 16.dp),
		)
		if (state.opened != null) {
			PlanSheet(
				state = state,
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun PlanHeader(
	state: PlanStore.State.Content,
	onIntent: (PlanStore.Intent) -> Unit,
) {
	val border = palette.borderDefault
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.bar)
			.drawBehind {
				val stroke = 1.dp.toPx()
				drawLine(
					border,
					Offset(0f, size.height),
					Offset(size.width, size.height), stroke
				)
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
				.clickable {
					onIntent(PlanStore.Intent.Back)
				}
				.padding(4.dp),
		)

		Column(modifier = Modifier.weight(1f)) {
			Text(
				text = stringResource(
					R.string.plan_title,
					state.sprint
				),
				style = MeridianType.bodyDefault,
				color = palette.textPrimary,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis,
			)

			Text(
				text = state.epicName,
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
	state: PlanStore.State.Content,
	onIntent: (PlanStore.Intent) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 16.dp, vertical = 10.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(8.dp),
	) {
		PlanChip(
			text = stringResource(R.string.plan_week),
			selected = state.scale == PlanScale.Week
		) {
			onIntent(PlanStore.Intent.Scale(PlanScale.Week))
		}

		PlanChip(
			text = stringResource(R.string.plan_sprint),
			selected = state.scale == PlanScale.Sprint
		) {
			onIntent(PlanStore.Intent.Scale(PlanScale.Sprint))
		}

		PlanChip(
			text = stringResource(R.string.plan_month),
			selected = state.scale == PlanScale.Month
		) {
			onIntent(PlanStore.Intent.Scale(PlanScale.Month))
		}

		Spacer(modifier = Modifier.weight(1f))

		Text(
			text = stringResource(R.string.plan_today),
			style = MeridianType.labelOverline,
			color = palette.accentPrimary,
			modifier = Modifier
				.clip(RoundedCornerShape(14.dp))
				.background(palette.field)
				.clickable {
					onIntent(PlanStore.Intent.Today)
				}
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
private fun PlanLegend(state: PlanStore.State.Content) {
	FlowRow(
		modifier = Modifier.padding(
			horizontal = 16.dp,
			vertical = 8.dp
		),
		horizontalArrangement = Arrangement.spacedBy(6.dp),
		verticalArrangement = Arrangement.spacedBy(6.dp),
	) {
		state.tasks.map { it.status }.distinct().filter {
			it.isNotBlank()
		}.forEach { status ->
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

		Text(
			text = text,
			style = MeridianType.labelOverline,
			color = color
		)
	}
}

@Composable
private fun PlanJiraButton(
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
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
