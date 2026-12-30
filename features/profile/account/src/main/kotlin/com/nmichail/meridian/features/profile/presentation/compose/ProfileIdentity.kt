package com.nmichail.meridian.features.profile.presentation.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.photo.PhotoMark
import com.nmichail.meridian.component.photo.PhotoPicker
import com.nmichail.meridian.component.ui.field.MUiTextField
import com.nmichail.meridian.component.ui.field.model.MUiFieldIcon
import com.nmichail.meridian.component.ui.field.model.MUiTextFieldModel
import com.nmichail.meridian.component.ui.status.statusNote
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.profile.R
import com.nmichail.meridian.features.profile.presentation.ProfileStore

@Composable
internal fun IdentityCard(
	content: ProfileStore.State.Content,
	onIntent: (ProfileStore.Intent) -> Unit,
) {
	var picking by remember { mutableStateOf(false) }

	val openPicker = {
		if (!content.installing) {
			picking = true
		}
	}

	Column(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(22.dp))
			.background(palette.surface)
			.padding(16.dp),
		verticalArrangement = Arrangement.spacedBy(14.dp),
	) {
		Row(
			horizontalArrangement = Arrangement.spacedBy(14.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			PhotoMark(
				name = content.name,
				photoId = content.photo,
				enabled = !content.installing,
				onOpen = openPicker,
			)

			Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
				Text(
					text = content.name,
					style = MeridianType.titleCard,
					color = palette.textPrimary,
					modifier = Modifier.testTag(ProfileTags.NAME),
				)

				ProfileStatusNote(
					online = content.online,
					lastSeenAt = content.lastSeenAt
				)
			}
		}

		StatusEditor(
			content = content,
			onIntent = onIntent,
		)

		VacationBanner(until = content.vacationUntil)
	}

	PhotoPicker(
		open = picking,
		onDismiss = { picking = false },
		onPhoto = { bytes, type ->
			onIntent(
				ProfileStore.Intent.InstallPhoto(
					bytes = bytes,
					type = type
				)
			)
		},
	)
}

@Composable
private fun ProfileStatusNote(online: Boolean, lastSeenAt: String) {
	val note = statusNote(
		online = online,
		lastSeenAt = lastSeenAt,
		onlineShown = false,
	)

	if (note.isEmpty()) {
		return
	}

	Text(
		text = note,
		style = MeridianType.captionDefault,
		color = palette.textSecondary,
		modifier = Modifier.padding(top = 8.dp),
	)
}

@Composable
private fun StatusEditor(
	content: ProfileStore.State.Content,
	onIntent: (ProfileStore.Intent) -> Unit,
) {
	val draft = content.statusDraft

	if (draft == null) {
		StatusButton(
			text = content.status.ifEmpty { stringResource(R.string.profile_set_status) },
			icon = content.status.isEmpty(),
			onIntent = onIntent,
		)

		return
	}

	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(8.dp),
	) {
		MUiTextField(
			model = MUiTextFieldModel(
				icon = MUiFieldIcon.None,
				value = draft,
				placeholder = stringResource(R.string.profile_set_status),
			),
			onValueChange = { value ->
				onIntent(ProfileStore.Intent.ChangeStatus(value = value))
			},
			onDone = {
				onIntent(ProfileStore.Intent.SaveStatus)
			},
			modifier = Modifier
				.weight(1f)
				.testTag(ProfileTags.STATUS_FIELD),
		)

		StatusCheck(onIntent = onIntent)
	}
}

@Composable
private fun StatusCheck(onIntent: (ProfileStore.Intent) -> Unit) {
	Box(
		modifier = Modifier
			.size(32.dp)
			.testTag(ProfileTags.STATUS_SAVE)
			.clickable {
				onIntent(ProfileStore.Intent.SaveStatus)
			},
		contentAlignment = Alignment.Center,
	) {
		Image(
			painter = painterResource(R.drawable.ic_profile_check),
			contentDescription = stringResource(R.string.profile_save_status),
			colorFilter = ColorFilter.tint(palette.textPrimary),
			modifier = Modifier.size(22.dp),
		)
	}
}

@Composable
private fun StatusButton(
	text: String,
	icon: Boolean,
	onIntent: (ProfileStore.Intent) -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable {
				onIntent(ProfileStore.Intent.StartStatus)
			}
			.border(
				width = 1.dp,
				color = palette.borderDefault,
				shape = RoundedCornerShape(14.dp)
			)
			.clip(RoundedCornerShape(14.dp))
			.background(palette.field)
			.padding(
				horizontal = 14.dp,
				vertical = 12.dp
			),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		if (icon) {
			Image(
				painter = painterResource(R.drawable.ic_profile_smile),
				contentDescription = null,
				colorFilter = ColorFilter.tint(palette.textPrimary),
				modifier = Modifier.size(22.dp),
			)
		}

		Text(
			text = text,
			style = MeridianType.bodyDefault,
			color = palette.textPrimary,
			modifier = Modifier.testTag(ProfileTags.STATUS),
		)
	}
}

@Composable
private fun VacationBanner(until: String) {
	if (until.isEmpty()) {
		return
	}

	Text(
		text = stringResource(R.string.profile_vacation_title, until),
		modifier = Modifier
			.fillMaxWidth()
			.testTag(ProfileTags.VACATION),
		style = MeridianType.bodySmall,
		color = palette.textPrimary,
		textAlign = TextAlign.Center,
	)
}