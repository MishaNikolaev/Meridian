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
import com.nmichail.meridian.features.calls.catalog.domain.entity.ConferencePerson
import com.nmichail.meridian.features.calls.catalog.presentation.CallsIntent
import java.time.LocalDateTime
import com.nmichail.meridian.shared.calls.domain.entity.PlannedGuest

@Composable
internal fun PlanConference(
	link: String,
	day: Int,
	slot: Int?,
	title: String,
	guests: List<PlannedGuest>,
	people: List<ConferencePerson>,
	onIntent: (CallsIntent) -> Unit,
) {
	var length by rememberSaveable { mutableIntStateOf(1) }
	var record by rememberSaveable { mutableStateOf(false) }
	val lengths = stringArrayResource(R.array.calls_lengths).toList()
	val date = planLabel(day)
	val time = slot?.let { index -> stringResource(planSlotLabels[index]) }
	val whenText = if (time == null) date else stringResource(R.string.calls_planned_when, date, time)
	val details = if (time == null) {
		stringResource(R.string.calls_planned_when, date, lengths[length])
	} else {
		stringResource(R.string.calls_planned_line, date, time, lengths[length])
	}

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page)
			.imePadding()
			.verticalScroll(rememberScrollState()),
	) {
		FormBar(title = stringResource(R.string.calls_plan_title), onBack = { onIntent(CallsIntent.Back) })
		PlanBody(
			title = title,
			whenText = whenText,
			lengths = lengths,
			length = length,
			guests = guests,
			people = people,
			record = record,
			link = link,
			onLength = { length = it },
			onRecord = { record = it },
			onIntent = onIntent,
		)
		FormButton(
			label = stringResource(R.string.calls_plan),
			onClick = {
				val moment = LocalDateTime.now()
				onIntent(
					CallsIntent.SavePlan(
						title = title,
						details = details,
						startsAt = planStartsAt(day, slot, moment),
						endsAt = planEndsAt(day, slot, length, moment),
						record = record,
					),
				)
			},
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
private fun PlanPeople(
	guests: List<PlannedGuest>,
	people: List<ConferencePerson>,
	onPeople: () -> Unit,
) {
	Text(
		text = stringResource(R.string.calls_people),
		style = MeridianType.captionSmall,
		color = palette.textSecondary,
	)
	FormCard {
		Participants(guests = guests, people = people)
		FormLine(
			icon = R.drawable.ic_call_person_add,
			caption = stringResource(R.string.calls_add_people),
			value = stringResource(R.string.calls_invite_hint),
			modifier = Modifier.clickable(onClick = onPeople),
		)
	}
}

@Composable
private fun PlanBody(
	title: String,
	whenText: String,
	lengths: List<String>,
	length: Int,
	guests: List<PlannedGuest>,
	people: List<ConferencePerson>,
	record: Boolean,
	link: String,
	onLength: (Int) -> Unit,
	onRecord: (Boolean) -> Unit,
	onIntent: (CallsIntent) -> Unit,
) {
	Column(
		modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
		verticalArrangement = Arrangement.spacedBy(10.dp),
	) {
		FormCard {
			FormName(value = title, onValue = { onIntent(CallsIntent.ChangeDraftTitle(it)) })
			ConferencePhotoLine { bytes, type ->
				onIntent(CallsIntent.InstallPhoto(bytes = bytes, type = type))
			}
			FormLine(
				icon = R.drawable.ic_call_calendar,
				caption = stringResource(R.string.calls_date),
				value = whenText,
				modifier = Modifier.clickable { onIntent(CallsIntent.OpenFind) },
			)
			LengthLine(options = lengths, selected = length, onSelect = onLength)
		}
		PlanPeople(guests = guests, people = people, onPeople = { onIntent(CallsIntent.OpenPeople) })
		PlanOptions(record = record, onRecord = onRecord)
	}
	Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
		FormCard { ConferenceLinkLine(link = link, title = title) }
	}
}

@Composable
private fun PlanOptions(record: Boolean, onRecord: (Boolean) -> Unit) {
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
		SwitchLine(
			title = stringResource(R.string.calls_record),
			hint = "",
			checked = record,
			onClick = { onRecord(!record) },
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
