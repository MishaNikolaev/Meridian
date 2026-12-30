package com.nmichail.meridian.features.profile.busy.presentation.compose

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.calendar.MUiCalendarWeek
import com.nmichail.meridian.component.ui.error.MUiErrorInPlace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.profile.busy.R
import com.nmichail.meridian.features.profile.busy.presentation.BusyStore
import java.time.LocalDate
import kotlinx.coroutines.flow.StateFlow

@Composable
internal fun BusyScreen(
	state: StateFlow<BusyStore.State>,
	onIntent: (BusyStore.Intent) -> Unit
) {
	val current by state.collectAsStateWithLifecycle()
	val screen = current

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page)
			.testTag(BusyTags.ROOT)
	) {
		BusyBar(
			onBack = {
				onIntent(BusyStore.Intent.Back)
			}
		)

		val day = when (screen) {
			BusyStore.State.Initial    -> return@Column
			is BusyStore.State.Loading -> screen.day
			is BusyStore.State.Content -> screen.day
			is BusyStore.State.Error   -> screen.day
		}
		val updating = when (screen) {
			is BusyStore.State.Content -> screen.updating
			is BusyStore.State.Initial,
			is BusyStore.State.Loading,
			is BusyStore.State.Error,
									   -> false
		}

		Column(
			modifier = Modifier
				.fillMaxWidth()
				.verticalScroll(rememberScrollState())
				.padding(
					horizontal = 16.dp,
					vertical = 12.dp
				),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			MUiCalendarWeek(
				selected = day,
				today = LocalDate.now(),
				enabled = !updating,
				onSelect = {
					onIntent(BusyStore.Intent.PickDay(it))
				},
			)
			BusySchedule(screen, onIntent)
		}
	}
}

@Composable
private fun BusyBar(onBack: () -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(start = 8.dp, end = 16.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		IconButton(
			onClick = onBack,
			modifier = Modifier.size(48.dp)
		) {
			Icon(
				painter = painterResource(UiR.drawable.ic_back),
				contentDescription = stringResource(UiR.string.error_back),
				tint = palette.textPrimary,
				modifier = Modifier.size(16.dp),
			)
		}

		Text(
			text = stringResource(R.string.busy_title),
			style = MeridianType.titleCard,
			color = palette.textPrimary,
			modifier = Modifier
				.padding(start = 4.dp)
				.testTag(BusyTags.TITLE),
		)
	}
}

@Composable
private fun BusySchedule(
	schedule: BusyStore.State,
	onIntent: (BusyStore.Intent) -> Unit
) {
	Text(
		text = stringResource(R.string.busy_hint),
		style = MeridianType.bodySmall,
		color = palette.textSecondary,
		modifier = Modifier.padding(top = 8.dp),
	)
	when (schedule) {
		BusyStore.State.Initial    -> Unit

		is BusyStore.State.Loading -> Box(
			modifier = Modifier
				.fillMaxWidth()
				.heightIn(min = 88.dp),
			contentAlignment = Alignment.Center,
		) {
			CircularProgressIndicator(modifier = Modifier.size(28.dp), color = palette.textPrimary)
		}

		is BusyStore.State.Error   -> MUiErrorInPlace(
			message = stringResource(schedule.message),
			retry = stringResource(UiR.string.error_retry),
			back = stringResource(UiR.string.error_back),
			onRetry = {
				onIntent(BusyStore.Intent.Load)
			},
			onBack = {
				onIntent(BusyStore.Intent.Back)
			},
			modifier = Modifier.fillMaxWidth(),
		)

		is BusyStore.State.Content -> BusySlots(schedule) {
			onIntent(BusyStore.Intent.Toggle(it))
		}
	}
}

@Composable
private fun BusySlots(
	schedule: BusyStore.State.Content,
	onToggle: (Int) -> Unit
) {
	Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
		planSlotLabels.indices.chunked(2)
			.forEach { row ->
				Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
					row.forEach { index ->
						BusySlot(
							label = stringResource(planSlotLabels[index]),
							busy = index in schedule.slots,
							enabled = !schedule.updating,
							modifier = Modifier.weight(1f),
							onToggle = {
								onToggle(index)
							},
						)
					}
				}
			}
	}
}

@Composable
private fun BusySlot(
	label: String,
	busy: Boolean,
	enabled: Boolean,
	modifier: Modifier,
	onToggle: () -> Unit,
) {
	val shape = RoundedCornerShape(14.dp)
	val background = if (busy) palette.textPrimary else palette.surface
	val foreground = if (busy) palette.surface else palette.textPrimary
	val border = if (busy) background else palette.borderDefault
	val status = if (busy) R.string.busy_slot_busy else R.string.busy_slot_free
	val statusColor = if (busy) foreground else palette.textSecondary

	Column(
		modifier = modifier
			.clip(shape)
			.background(background)
			.border(
				width = 1.dp,
				color = border,
				shape = shape,
			)
			.toggleable(
				value = busy,
				enabled = enabled,
				role = Role.Checkbox,
				onValueChange = {
					onToggle()
				},
			)
			.padding(
				horizontal = 12.dp,
				vertical = 10.dp
			),
		verticalArrangement = Arrangement.spacedBy(2.dp),
	) {
		Text(
			text = label,
			style = MeridianType.bodyName,
			color = foreground,
		)
		Text(
			text = stringResource(status),
			style = MeridianType.captionSmall,
			color = statusColor,
		)
	}
}