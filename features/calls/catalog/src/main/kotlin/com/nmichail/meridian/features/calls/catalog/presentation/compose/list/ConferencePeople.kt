package com.nmichail.meridian.features.calls.catalog.presentation.compose.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.photo.PhotoFace
import com.nmichail.meridian.component.ui.field.MUiSearchField
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.calls.catalog.R
import com.nmichail.meridian.features.calls.catalog.domain.entity.ConferencePerson
import com.nmichail.meridian.features.calls.catalog.presentation.CallsIntent
import com.nmichail.meridian.shared.calls.domain.entity.PlannedGuest

@Composable
internal fun ConferencePeople(
	candidates: List<ConferencePerson>,
	guests: List<PlannedGuest>,
	query: String,
	onIntent: (CallsIntent) -> Unit,
) {
	val picked = guests.map { guest -> guest.userId }.toSet()
	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		FormBar(
			title = stringResource(R.string.calls_add_people),
			onBack = { onIntent(CallsIntent.Back) },
		)

		MUiSearchField(
			value = query,
			onValueChange = { value -> onIntent(CallsIntent.ChangeGuestQuery(query = value)) },
			open = true,
			placeholder = stringResource(R.string.calls_people_search),
			hint = palette.textTertiary,
		)
		if (candidates.isEmpty()) {
			Text(
				text = stringResource(R.string.calls_people_empty),
				style = MeridianType.bodyDefault,
				color = palette.textSecondary,
				modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
			)
		} else {
			LazyColumn(modifier = Modifier.fillMaxWidth()) {
				items(items = candidates, key = { person -> person.userId }) { person ->
					PersonLine(
						person = person,
						picked = person.userId in picked,
						onIntent = onIntent,
					)
				}
			}
		}
	}
}

@Composable
private fun PersonLine(
	person: ConferencePerson,
	picked: Boolean,
	onIntent: (CallsIntent) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable { onIntent(CallsIntent.PickGuest(userId = person.userId)) }
			.padding(horizontal = 16.dp, vertical = 8.dp),
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		PhotoFace(
			name = person.name,
			photoId = person.photoId,
			photoUri = person.photo,
			size = 46.dp,
			style = MeridianType.captionDefault,
		)

		Text(
			text = person.name,
			style = MeridianType.bodyName.copy(fontWeight = FontWeight.SemiBold),
			color = palette.textPrimary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)

		Checkbox(
			checked = picked,
			onCheckedChange = null,
			colors = CheckboxDefaults.colors(
				checkedColor = palette.accentPrimary,
				uncheckedColor = palette.textSecondary,
				checkmarkColor = palette.textOnAccent,
			),
		)
	}
}

@Composable
internal fun Participants(
	guests: List<PlannedGuest>,
	people: List<ConferencePerson> = emptyList(),
) {
	if (guests.isEmpty()) {
		Text(
			text = stringResource(R.string.calls_people_none),
			style = MeridianType.bodyDefault,
			color = palette.textSecondary,
			modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
		)
		return
	}

	guests.forEach { guest ->
		ParticipantLine(
			guest = guest,
			person = people.find { person -> person.userId == guest.userId },
		)
	}
}

@Composable
private fun ParticipantLine(guest: PlannedGuest, person: ConferencePerson?) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 16.dp, vertical = 8.dp),
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		PhotoFace(
			name = guest.name,
			photoId = person?.photoId.orEmpty(),
			photoUri = person?.photo.orEmpty(),
			size = 40.dp,
			style = MeridianType.captionDefault,
		)

		Text(
			text = guest.name,
			style = MeridianType.bodyName.copy(fontWeight = FontWeight.SemiBold),
			color = palette.textPrimary,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
		)
	}
}