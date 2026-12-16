package com.nmichail.meridian.features.conversation.presentation.compose.poll

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nmichail.meridian.component.ui.control.MUiSwitch
import com.nmichail.meridian.component.ui.control.model.MUiSwitchModel
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R
import com.nmichail.meridian.component.ui.R as UiR

@Composable
internal fun PollBar(onClose: () -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.background(palette.page)
			.padding(horizontal = 4.dp, vertical = 4.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Box(
			modifier = Modifier
				.size(44.dp)
				.clickable(onClick = onClose),
			contentAlignment = Alignment.Center,
		) {
			Image(
				painter = painterResource(UiR.drawable.ic_close),
				contentDescription = stringResource(UiR.string.error_back),
				colorFilter = ColorFilter.tint(palette.textSecondary),
				modifier = Modifier.size(14.dp),
			)
		}

		Text(
			text = stringResource(R.string.conversation_poll_new),
			style = MeridianType.bodyName,
			color = palette.textPrimary,
			textAlign = TextAlign.Center,
			maxLines = 1,
			overflow = TextOverflow.Ellipsis,
			modifier = Modifier.weight(1f),
		)

		Spacer(modifier = Modifier.size(44.dp))
	}
}

@Composable
internal fun PollSectionTitle(text: String) {
	Text(
		text = text,
		style = MeridianType.captionSmall,
		color = palette.textSecondary,
		modifier = Modifier.padding(horizontal = 4.dp),
	)
}

@Composable
internal fun PollCard(content: @Composable () -> Unit) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(16.dp))
			.background(palette.surface),
	) {
		content()
	}
}

@Composable
internal fun PollField(
	value: String,
	hint: String,
	onValue: (String) -> Unit,
) {
	BasicTextField(
		value = value,
		onValueChange = onValue,
		textStyle = MeridianType.bodyRegular.copy(color = palette.textPrimary),
		cursorBrush = SolidColor(palette.accentPrimary),
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 16.dp, vertical = 16.dp),
		decorationBox = { inner ->
			Box {
				if (value.isEmpty()) {
					Text(text = hint, style = MeridianType.bodyRegular, color = palette.textTertiary)
				}

				inner()
			}
		},
	)
}

@Composable
internal fun PollOptionRow(
	value: String,
	onValue: (String) -> Unit,
	onRemove: (() -> Unit)?,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 12.dp, vertical = 12.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		Image(
			painter = painterResource(R.drawable.ic_drag_handle),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.textTertiary),
			modifier = Modifier.size(20.dp),
		)

		BasicTextField(
			value = value,
			onValueChange = onValue,
			textStyle = MeridianType.bodyRegular.copy(color = palette.textPrimary),
			cursorBrush = SolidColor(palette.accentPrimary),
			modifier = Modifier.weight(1f),
			decorationBox = { inner ->
				Box {
					if (value.isEmpty()) {
						Text(
							text = stringResource(R.string.conversation_poll_option),
							style = MeridianType.bodyRegular,
							color = palette.textTertiary,
						)
					}
					inner()
				}
			},
		)

		if (onRemove != null) {
			Image(
				painter = painterResource(R.drawable.ic_poll_close),
				contentDescription = null,
				colorFilter = ColorFilter.tint(palette.textTertiary),
				modifier = Modifier
					.size(18.dp)
					.clickable(onClick = onRemove),
			)
		}
	}
}

@Composable
internal fun PollAddRow(onClick: () -> Unit) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = onClick)
			.padding(horizontal = 12.dp, vertical = 14.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(10.dp),
	) {
		Image(
			painter = painterResource(R.drawable.ic_add),
			contentDescription = null,
			colorFilter = ColorFilter.tint(palette.accentPrimary),
			modifier = Modifier.size(20.dp),
		)

		Text(
			text = stringResource(R.string.conversation_poll_add),
			style = MeridianType.bodyDefault,
			color = palette.accentPrimary,
		)
	}
}

@Composable
internal fun PollSwitchRow(
	title: String,
	checked: Boolean,
	onClick: () -> Unit,
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = onClick)
			.padding(horizontal = 16.dp, vertical = 14.dp),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(14.dp),
	) {
		Text(
			text = title,
			style = MeridianType.bodyDefault,
			color = palette.textPrimary,
			modifier = Modifier.weight(1f),
		)

		MUiSwitch(model = MUiSwitchModel(checked = checked), onClick = onClick)
	}
}

@Composable
@Suppress("MagicNumber")
internal fun PollSend(ready: Boolean, onSend: () -> Unit) {
	Text(
		text = stringResource(R.string.conversation_poll_submit),
		style = MeridianType.bodyName,
		color = palette.textOnAccent,
		modifier = Modifier
			.fillMaxWidth()
			.navigationBarsPadding()
			.padding(horizontal = 16.dp, vertical = 12.dp)
			.clip(RoundedCornerShape(14.dp))
			.background(palette.accentPrimary.copy(alpha = if (ready) 1f else 0.4f))
			.clickable(enabled = ready, onClick = onSend)
			.padding(vertical = 16.dp),
		textAlign = TextAlign.Center,
	)
}