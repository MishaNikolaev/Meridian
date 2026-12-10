package com.nmichail.meridian.features.calls.catalog.presentation.compose.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.time.LocalTime
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.calls.catalog.R
import com.nmichail.meridian.features.calls.catalog.presentation.PLAN_DAYS
import com.nmichail.meridian.features.calls.catalog.presentation.planLabel
import com.nmichail.meridian.features.calls.catalog.presentation.planNumber
import com.nmichail.meridian.features.calls.catalog.presentation.passedSlots
import com.nmichail.meridian.features.calls.catalog.presentation.planSlotLabels
import com.nmichail.meridian.features.contacts.domain.entity.Contact
import com.nmichail.meridian.shared.busy.domain.entity.BusyPerson

@Composable
internal fun FindTime(
	day: Int,
	slot: Int?,
	busyPersons: List<BusyPerson>?,
	contactList: List<Contact>,
	free: List<Int>,
	onDay: (Int) -> Unit,
	onSlot: (Int) -> Unit,
	onBack: () -> Unit,
) {
	val passed = passedSlots(day, LocalTime.now())
	var window by remember(day) {
		mutableIntStateOf(slot?.takeIf { index -> index !in passed } ?: free.firstOrNull { index -> index !in passed } ?: 0)
	}

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		FormBar(stringResource(R.string.calls_find), onBack)
		Column(
			modifier = Modifier
				.weight(1f)
				.verticalScroll(rememberScrollState())
				.padding(horizontal = 16.dp, vertical = 8.dp),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			DayBar(day, onDay)
			if (busyPersons != null) {
				BusyTable(busyPersons, contactList)
				SlotList(
					selected = window.takeIf { index -> index !in passed } ?: -1,
					passed = passed,
				) { index ->
					if (index !in passed) {
						window = index
					}
				}
			}
		}
		val picked = window.takeIf { index -> index !in passed }?.let { index -> planSlotLabels.getOrNull(index) }
		FormButton(
			label = if (picked == null || busyPersons == null) {
				stringResource(R.string.calls_none)
			} else {
				stringResource(R.string.calls_pick, stringResource(picked))
			},
			onClick = {
				val index = window.takeIf { value -> value !in passed }
				if (index != null && busyPersons != null) {
					onSlot(index)
				}
			},
			inset = false,
		)
	}
}

@Composable
private fun DayBar(day: Int, onDay: (Int) -> Unit) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(18.dp))
			.background(palette.surface)
			.padding(horizontal = 12.dp, vertical = 10.dp),
		verticalArrangement = Arrangement.spacedBy(8.dp),
	) {
		Text(
			text = planLabel(day),
			style = MeridianType.bodyDefault,
			color = palette.textPrimary,
			modifier = Modifier.fillMaxWidth(),
			textAlign = androidx.compose.ui.text.style.TextAlign.Center,
		)
		Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
			repeat(times = PLAN_DAYS) { index ->
				val on = index == day
				Text(
					text = planNumber(index),
					style = MeridianType.captionSmall,
					color = if (on) palette.textOnAccent else palette.textPrimary,
					textAlign = androidx.compose.ui.text.style.TextAlign.Center,
					modifier = Modifier
						.weight(1f)
						.clip(RoundedCornerShape(10.dp))
						.background(if (on) palette.textPrimary else palette.page)
						.clickable { onDay(index) }
						.padding(vertical = 8.dp),
				)
			}
		}
	}
}

@Composable
private fun SlotList(selected: Int, passed: Set<Int>, onSelect: (Int) -> Unit) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(20.dp))
			.background(palette.surface),
	) {
		planSlotLabels.forEachIndexed { index, label ->
			val on = index == selected
			val closed = index in passed
			Text(
				text = stringResource(label),
				style = MeridianType.bodyDefault,
				color = when {
					on -> palette.textOnAccent
					closed -> palette.textSecondary
					else -> palette.textPrimary
				},
				modifier = Modifier
					.fillMaxWidth()
					.background(if (on) palette.textPrimary else palette.surface)
					.then(if (closed) Modifier else Modifier.clickable { onSelect(index) })
					.padding(horizontal = 16.dp, vertical = 12.dp),
			)
		}
	}
}

@Composable
private fun BusyTable(busyPersons: List<BusyPerson>, contactList: List<Contact>) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(20.dp))
			.background(palette.surface)
			.padding(vertical = 8.dp),
	) {
		Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 6.dp)) {
			Box(modifier = Modifier.width(92.dp))
			listOf("9", "10", "11", "12", "13", "14", "15", "16", "17", "18").forEach { hour ->
				Text(
					text = hour,
					style = MeridianType.captionSmall,
					color = palette.textSecondary,
					modifier = Modifier.weight(1f),
					textAlign = androidx.compose.ui.text.style.TextAlign.Center,
				)
			}
		}
		busyPersons.forEach { person ->
			val photo = contactList.firstOrNull { contact -> contact.userId == person.userId }?.photo.orEmpty()
			BusyLine(person, photo)
		}
	}
}

@Composable
private fun BusyLine(person: BusyPerson, photo: String) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.height(36.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		PhotoFace(
			name = person.name,
			size = 22.dp,
			userId = person.userId,
			photoUri = photo,
			style = MeridianType.captionSmall,
			modifier = Modifier.padding(start = 10.dp),
		)
		Text(
			text = person.name,
			style = MeridianType.captionSmall,
			color = palette.textPrimary,
			maxLines = 1,
			modifier = Modifier
				.padding(start = 6.dp)
				.width(54.dp),
		)
		listOf("9", "10", "11", "12", "13", "14", "15", "16", "17", "18").forEachIndexed { index, _ ->
			Box(
				modifier = Modifier
					.weight(1f)
					.fillMaxSize(),
				contentAlignment = Alignment.Center,
			) {
				Box(
					modifier = Modifier
						.align(Alignment.CenterStart)
						.width(1.dp)
						.fillMaxSize()
						.background(Color(color = 0xFFEEF1F6)),
				)
				if (index in person.slots) {
					Box(
						modifier = Modifier
							.size(width = 18.dp, height = 16.dp)
							.clip(RoundedCornerShape(8.dp))
							.background(Color(color = 0xFF2563EB)),
					)
				}
			}
		}
	}
}