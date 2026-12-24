package com.nmichail.meridian.features.calls.catalog.presentation.compose.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.photo.PhotoPicker
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.control.MUiSwitch
import com.nmichail.meridian.component.ui.control.model.MUiSwitchModel
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.SelectedTheme
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.calls.catalog.R
import com.nmichail.meridian.features.calls.catalog.domain.entity.ConferencePerson
import com.nmichail.meridian.features.calls.catalog.presentation.CallsIntent
import com.nmichail.meridian.shared.calls.domain.entity.PlannedGuest

@Composable
internal fun StartConference(
	link: String,
	title: String,
	guests: List<PlannedGuest>,
	people: List<ConferencePerson>,
	onIntent: (CallsIntent) -> Unit,
) {

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		FormBar(stringResource(R.string.calls_start_title)) { onIntent(CallsIntent.Back) }
		Column(
			modifier = Modifier
				.weight(1f)
				.verticalScroll(rememberScrollState())
				.padding(horizontal = 16.dp, vertical = 12.dp),
			verticalArrangement = Arrangement.spacedBy(10.dp),
		) {
			FormCard {
				FormName(value = title, onValue = { onIntent(CallsIntent.ChangeDraftTitle(it)) })
				ConferencePhotoLine { bytes, type ->
					onIntent(CallsIntent.InstallPhoto(bytes = bytes, type = type))
				}
				ConferenceLinkLine(link = link, title = title)
				Participants(guests = guests, people = people)
				FormLine(
					icon = R.drawable.ic_call_person_add,
					caption = stringResource(R.string.calls_invite),
					value = stringResource(R.string.calls_invite_hint),
					modifier = Modifier.clickable { onIntent(CallsIntent.OpenPeople) },
				)
			}
		}
		FormButton(
			label = stringResource(R.string.calls_start_title),
			onClick = { onIntent(CallsIntent.OpenMeeting(title = title.trim())) },
			inset = false,
		)
	}
}

@Composable
internal fun ConferencePhotoLine(onPhoto: (ByteArray, String) -> Unit) {
	var picking by remember { mutableStateOf(false) }
	FormLine(
		icon = R.drawable.ic_call_photo,
		caption = "",
		value = stringResource(R.string.calls_choose_photo),
		modifier = Modifier.clickable { picking = true },
	)
	PhotoPicker(
		open = picking,
		circle = false,
		onDismiss = { picking = false },
		onPhoto = onPhoto,
	)
}

@Composable
internal fun FormName(value: String, onValue: (String) -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 16.dp, vertical = 11.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Image(
			painter = painterResource(R.drawable.ic_call_edit),
			contentDescription = null,
			colorFilter = conferenceFormIconFilter(),
			modifier = Modifier.size(22.dp),
		)
		Column(modifier = Modifier.weight(1f)) {
			Text(
				text = stringResource(R.string.calls_name),
				style = MeridianType.captionSmall,
				color = palette.textSecondary,
			)
			BasicTextField(
				value = value,
				onValueChange = onValue,
				singleLine = true,
				textStyle = MeridianType.bodyDefault.copy(color = palette.textPrimary),
				cursorBrush = SolidColor(palette.accentPrimary),
				modifier = Modifier.fillMaxWidth(),
			)
		}
	}
}

@Composable
internal fun FormBar(title: String, onBack: () -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(
				horizontal = 16.dp,
				vertical = 14.dp
			),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Image(
			painter = painterResource(UiR.drawable.ic_back),
			contentDescription = stringResource(R.string.calls_back),
			colorFilter = conferenceFormIconFilter(),
			modifier = Modifier
				.size(16.dp)
				.clickable(onClick = onBack),
		)
		Text(text = title, style = MeridianType.titleCard, color = palette.textPrimary)
	}
}

@Composable
internal fun FormCard(content: @Composable () -> Unit) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(20.dp))
			.background(palette.surface)
			.padding(vertical = 4.dp),
		content = { content() },
	)
}

@Composable
internal fun FormLine(icon: Int, caption: String, value: String, modifier: Modifier) {
	Row(
		modifier = modifier
			.fillMaxWidth()
			.padding(horizontal = 16.dp, vertical = 11.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Image(
			painter = painterResource(icon),
			contentDescription = null,
			colorFilter = conferenceFormIconFilter(),
			modifier = Modifier.size(22.dp),
		)
		FormLineText(caption, value)
		Image(
			painter = painterResource(UiR.drawable.ic_chevron_right),
			contentDescription = null,
			colorFilter = conferenceFormIconFilter(),
			modifier = Modifier.size(24.dp),
		)
	}
}

@Composable
internal fun RowScope.FormLineText(caption: String, value: String) {
	Column(modifier = Modifier.weight(1f)) {
		if (caption.isNotEmpty()) {
			Text(text = caption, style = MeridianType.captionSmall, color = palette.textSecondary)
		}
		Text(text = value, style = MeridianType.bodyDefault, color = palette.textPrimary)
	}
}

@Composable
internal fun SwitchLine(
	title: String,
	hint: String,
	checked: Boolean,
	onClick: () -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 16.dp, vertical = 10.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Column(modifier = Modifier.weight(1f)) {
			Text(text = title, style = MeridianType.bodyDefault, color = palette.textPrimary)
			if (hint.isNotEmpty()) {
				Text(text = hint, style = MeridianType.captionSmall, color = palette.textSecondary)
			}
		}
		MUiSwitch(
			model = MUiSwitchModel(checked = checked),
			onClick = onClick,
			compact = true,
		)
	}
}

@Composable
internal fun FormButton(label: String, onClick: () -> Unit, inset: Boolean = true) {
	Text(
		text = label,
		style = MeridianType.bodyName,
		color = palette.textOnAccent,
		modifier = Modifier
			.fillMaxWidth()
			.then(if (inset) Modifier.navigationBarsPadding() else Modifier)
			.padding(
				start = 16.dp,
				end = 16.dp,
				top = 16.dp,
				bottom = if (inset) 16.dp else 8.dp,
			)
			.clip(RoundedCornerShape(16.dp))
			.background(palette.textPrimary)
			.clickable(onClick = onClick)
			.padding(vertical = 15.dp),
		textAlign = TextAlign.Center,
	)
}

@Composable
internal fun conferenceFormIconFilter(): ColorFilter? =
	if (SelectedTheme.isDarkTheme()) ColorFilter.tint(Color.White) else null
