package com.nmichail.meridian.features.calls.catalog.presentation.compose.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.ClipData
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.core.network.config.withConferenceTitle
import com.nmichail.meridian.component.photo.PhotoPicker
import com.nmichail.meridian.component.ui.R as UiR
import com.nmichail.meridian.component.ui.control.MUiSwitch
import com.nmichail.meridian.component.ui.control.model.MUiSwitchModel
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.calls.catalog.R

@Composable
internal fun StartConference(
	link: String,
	onBack: () -> Unit,
	onStart: (String) -> Unit,
	onPhoto: (ByteArray, String) -> Unit,
) {
	var title by rememberSaveable { mutableStateOf("") }
	val clipboard = LocalClipboard.current
	val shared = link.withConferenceTitle(title)

	Column(
		modifier = Modifier
			.fillMaxSize()
			.background(palette.page),
	) {
		FormBar(stringResource(R.string.calls_start_title), onBack)
		Column(
			modifier = Modifier
				.weight(1f)
				.padding(horizontal = 16.dp, vertical = 12.dp),
			verticalArrangement = Arrangement.spacedBy(10.dp),
		) {
			FormCard {
				FormName(value = title, onValue = { title = it })
				ConferencePhotoLine(onPhoto)
				FormLine(
					icon = R.drawable.ic_call_link,
					caption = stringResource(R.string.calls_link),
					value = shared,
					trailing = R.drawable.ic_call_copy,
					onTrailing = {
						clipboard.nativeClipboard.setPrimaryClip(ClipData.newPlainText("text", shared))
					},
				)
				FormLine(
					icon = R.drawable.ic_call_person_add,
					caption = stringResource(R.string.calls_invite),
					value = stringResource(R.string.calls_invite_hint),
					trailing = UiR.drawable.ic_chevron_right,
				)
			}
		}
		FormButton(
			label = stringResource(R.string.calls_start_title),
			onClick = { onStart(title.trim()) },
			inset = false,
		)
	}
}

@Composable
internal fun ConferencePhotoLine(
	onPhoto: (ByteArray, String) -> Unit,
	trailingSize: Dp = 24.dp,
) {
	var picking by remember { mutableStateOf(false) }
	FormLine(
		icon = R.drawable.ic_call_photo,
		caption = "",
		value = stringResource(R.string.calls_choose_photo),
		trailing = UiR.drawable.ic_chevron_right,
		trailingSize = trailingSize,
		onClick = { picking = true },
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
internal fun FormLine(
	icon: Int,
	caption: String,
	value: String,
	trailing: Int? = null,
	trailingSize: Dp = 24.dp,
	onClick: (() -> Unit)? = null,
	onTrailing: (() -> Unit)? = null,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))
			.padding(horizontal = 16.dp, vertical = 11.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Image(
			painter = painterResource(icon),
			contentDescription = null,
			modifier = Modifier.size(22.dp),
		)
		Column(modifier = Modifier.weight(1f)) {
			if (caption.isNotEmpty()) {
				Text(text = caption, style = MeridianType.captionSmall, color = palette.textSecondary)
			}
			if (value.isNotEmpty()) {
				Text(text = value, style = MeridianType.bodyDefault, color = palette.textPrimary)
			}
		}
		if (trailing != null) {
			Image(
				painter = painterResource(trailing),
				contentDescription = null,
				modifier = Modifier
					.size(trailingSize)
					.then(if (onTrailing == null) Modifier else Modifier.clickable(onClick = onTrailing)),
			)
		}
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
		textAlign = androidx.compose.ui.text.style.TextAlign.Center,
	)
}