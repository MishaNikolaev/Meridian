package com.nmichail.meridian.features.person.presentation.compose

import android.content.ClipData
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.text.MUiLinkedText
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.SelectedTheme
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.component.ui.theme.select
import com.nmichail.meridian.features.person.R
import com.nmichail.meridian.features.person.presentation.PersonStore

@Composable
internal fun PersonFacts(
	state: PersonStore.State.Content,
	onIntent: (PersonStore.Intent) -> Unit
) {
	Column(
		modifier = Modifier.padding(
			top =
				if (state.corporate) 14.dp else 5.dp
		),
	) {
		if (state.corporate) {
			Text(
				text = stringResource(R.string.person_company),
				modifier = Modifier.padding(bottom = 14.dp),
				style = MeridianType.bodyName,
				color = palette.textPrimary,
			)
		}

		Column(
			modifier = Modifier
				.fillMaxWidth()
				.clip(RoundedCornerShape(20.dp))
				.background(palette.surface),
		) {
			PersonWork(state, onIntent)
			PersonContacts(state)
		}
	}
}

@Composable
private fun PersonWork(
	state: PersonStore.State.Content,
	onIntent: (PersonStore.Intent) -> Unit
) {
	if (state.corporate && state.server.isNotEmpty()) {
		PersonRow(
			R.drawable.ic_person_server, R.string.person_server,
			state.server,
			link = false,
			copy = false,
			onClick = null
		)
	}

	if (state.division.isNotEmpty()) {
		PersonRow(
			UiR.drawable.ic_building, R.string.person_division,
			state.division,
			link = false,
			copy = false,
			onClick = null
		)
	}

	if (state.department.isNotEmpty()) {
		PersonRow(
			UiR.drawable.ic_building, R.string.person_department,
			state.department,
			link = false,
			copy = false,
			onClick = null
		)
	}

	if (state.office.isNotEmpty()) {
		PersonRow(
			R.drawable.ic_person_office, R.string.person_office,
			state.office,
			link = false,
			copy = false,
			onClick = null
		)
	}

	if (state.manager.isNotEmpty()) {
		PersonRow(
			icon = R.drawable.ic_person_user,
			label = R.string.person_manager,
			value = state.manager,
			link = state.managerId.isNotEmpty(),
			copy = false,
			onClick = if (state.managerId.isEmpty()) {
				null
			} else {
				{ onIntent(PersonStore.Intent.OpenManager) }
			},
		)
	}
}

@Composable
private fun PersonContacts(state: PersonStore.State.Content) {
	if (state.position.isNotEmpty()) {
		PersonRow(
			R.drawable.ic_person_case, R.string.person_position,
			state.position,
			link = false,
			copy = false,
			onClick = null
		)
	}

	if (state.email.isNotEmpty()) {
		PersonRow(
			UiR.drawable.ic_mail, R.string.person_email,
			state.email,
			link = true,
			copy = false,
			mail = true,
			onClick = null
		)
	}

	if (state.phone.isNotEmpty()) {
		PersonRow(
			R.drawable.ic_person_phone, R.string.person_phone,
			state.phone,
			link = false,
			copy = true,
			onClick = null
		)
	}
}

@Composable
private fun PersonRow(
	icon: Int,
	label: Int,
	value: String,
	link: Boolean,
	copy: Boolean,
	onClick: (() -> Unit)?,
	mail: Boolean = false,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.then(
				if (onClick == null) {
					Modifier
				} else {
					Modifier.clickable(onClick = onClick)
				},
			)
			.padding(
				start = 16.dp,
				end = 14.dp,
				top = 12.dp,
				bottom = 12.dp,
			),
		horizontalArrangement = Arrangement.spacedBy(14.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Image(
			painter = painterResource(icon),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textSecondary),
			modifier = Modifier.size(22.dp),
		)

		PersonValue(
			label = label,
			value = value,
			link = link,
			mail = mail,
			modifier = Modifier.weight(1f),
		)

		if (copy) {
			CopyValue(value)
		}
	}
}

@Composable
private fun PersonValue(
	label: Int,
	value: String,
	link: Boolean,
	mail: Boolean,
	modifier: Modifier,
) {
	val clipboard = LocalClipboard.current

	Column(
		modifier = modifier,
		verticalArrangement = Arrangement.spacedBy(2.dp),
	) {
		if (mail) {
			MUiLinkedText(
				text = value,
				style = MeridianType.bodyDefault,
				modifier = Modifier,
				linkText = null,
				textColor = palette.accentPrimary,
				linkColor = if (SelectedTheme.isDarkTheme()) Color.White else palette.accentPrimary,
				maxLines = Int.MAX_VALUE,
				overflow = TextOverflow.Clip,
				onTextLayout = null,
				mentionColor = null,
				onLinkClick = {},
				onLinkLongClick = {
					clipboard.nativeClipboard.setPrimaryClip(
						ClipData.newPlainText("text", it),
					)
				},
				onMentionClick = {},
				selfId = "",
			)
		} else {
			Text(
				text = value,
				style = MeridianType.bodyDefault,
				color = select(
					active = link,
					on = palette.accentPrimary,
					off = palette.textPrimary,
				),
			)
		}

		Text(
			text = stringResource(label),
			style = MeridianType.captionSmall,
			color = palette.textSecondary,
		)
	}
}

@Composable
private fun CopyValue(value: String) {
	val clipboard = LocalClipboard.current

	Image(
		painter = painterResource(R.drawable.ic_person_copy),
		contentDescription = null,
		colorFilter = ColorFilter.tint(palette.accentPrimary),
		modifier = Modifier
			.size(20.dp)
			.clickable {
				clipboard.nativeClipboard.setPrimaryClip(
					ClipData.newPlainText("text", value),
				)
			},
	)
}