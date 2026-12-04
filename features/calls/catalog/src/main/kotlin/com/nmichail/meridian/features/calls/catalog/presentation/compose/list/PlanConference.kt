package com.nmichail.meridian.features.calls.catalog.presentation.compose.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.dialog.MUiDialog
import com.nmichail.meridian.component.ui.dialog.model.MUiDialogModel
import com.nmichail.meridian.component.ui.dialog.model.MUiDialogType
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.calls.catalog.R

@Composable
internal fun PlanConference(
	link: String,
	onBack: () -> Unit,
	onFind: () -> Unit,
	onPhoto: (ByteArray, String) -> Unit,
	onPlan: (String, String) -> Unit,
) {
	var title by rememberSaveable { mutableStateOf("") }
	var length by rememberSaveable { mutableIntStateOf(1) }
	val lengths = stringArrayResource(R.array.calls_lengths).toList()
	val date = stringResource(R.string.calls_plan_date)
	val time = stringResource(R.string.calls_plan_span)
	val details = stringResource(R.string.calls_planned_line, date, time, lengths[length])

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page)
			.imePadding()
			.verticalScroll(rememberScrollState()),
	) {
		FormBar(title = stringResource(R.string.calls_plan_title), onBack = onBack)
		Column(
			modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
			verticalArrangement = Arrangement.spacedBy(10.dp),
		) {
			FormCard {
				FormName(value = title, onValue = { title = it })
				ConferencePhotoLine(onPhoto)
				FormLine(
					icon = R.drawable.ic_call_calendar,
					caption = stringResource(R.string.calls_date),
					value = date,
					modifier = Modifier.clickable(onClick = onFind),
				)
				FormLine(
					icon = R.drawable.ic_call_clock,
					caption = stringResource(R.string.calls_span),
					value = time,
					modifier = Modifier,
				)
				LengthLine(options = lengths, selected = length, onSelect = { length = it })
			}
			PlanPeople()
			PlanOptions()
		}
		Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
			FormCard { ConferenceLinkLine(link = link, title = title) }
		}
		FormButton(
			label = stringResource(R.string.calls_plan),
			onClick = { onPlan(title, details) },
		)
	}
}

@Composable
private fun LengthLine(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
	var open by remember { mutableStateOf(false) }
	val label = stringResource(R.string.calls_length)
	FormLine(
		icon = R.drawable.ic_call_clock,
		caption = label,
		value = options[selected],
		modifier = Modifier.clickable { open = true },
	)
	if (!open) {
		return
	}
	val onClose = { open = false }
	MUiDialog(
		model = MUiDialogModel(
			type = MUiDialogType.List,
			title = label,
			message = "",
			cancel = stringResource(R.string.calls_cancel),
			confirm = stringResource(R.string.calls_done),
			options = options,
			selectedOption = selected,
			fieldLabel = "",
			fieldValue = "",
		),
		onDismiss = onClose,
		onCancel = onClose,
		onConfirm = onClose,
		onOptionSelected = onSelect,
	)
}

@Composable
private fun PlanPeople() {
	Text(
		text = stringResource(R.string.calls_people),
		style = MeridianType.captionSmall,
		color = palette.textSecondary,
	)
	FormCard {
		FormLine(
			icon = R.drawable.ic_call_person_add,
			caption = stringResource(R.string.calls_people_line),
			value = stringResource(R.string.calls_people_count),
			modifier = Modifier,
		)
		FormLine(
			icon = R.drawable.ic_call_person_add,
			caption = stringResource(R.string.calls_add_people),
			value = stringResource(R.string.calls_invite_hint),
			modifier = Modifier,
		)
	}
}

@Composable
private fun PlanOptions() {
	Text(
		text = stringResource(R.string.calls_settings),
		style = MeridianType.captionSmall,
		color = palette.textSecondary,
	)
	FormCard {
		PlanSwitch(
			title = stringResource(R.string.calls_lobby),
			hint = stringResource(R.string.calls_lobby_hint),
			initiallyChecked = true,
		)
		PlanSwitch(
			title = stringResource(R.string.calls_record),
			hint = "",
			initiallyChecked = false,
		)
		PlanSwitch(
			title = stringResource(R.string.calls_repeat),
			hint = "",
			initiallyChecked = false,
		)
	}
}

@Composable
private fun PlanSwitch(title: String, hint: String, initiallyChecked: Boolean) {
	var checked by remember { mutableStateOf(initiallyChecked) }
	SwitchLine(title = title, hint = hint, checked = checked, onClick = { checked = !checked })
}
