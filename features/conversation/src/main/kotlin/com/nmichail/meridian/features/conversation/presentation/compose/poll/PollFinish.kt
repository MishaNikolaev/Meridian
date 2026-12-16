package com.nmichail.meridian.features.conversation.presentation.compose.poll

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.conversation.R

@Composable
@Suppress("MagicNumber")
internal fun PollFinishAsk(
	onConfirm: () -> Unit,
	onCancel: () -> Unit,
) {
	Dialog(
		onDismissRequest = onCancel,
		properties = DialogProperties(
			usePlatformDefaultWidth = false,
			decorFitsSystemWindows = false,
		),
	) {
		val view = LocalView.current
		SideEffect {
			val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
			window.statusBarColor = Color.Transparent.toArgb()
			window.navigationBarColor = Color.Transparent.toArgb()
		}
		Box(
			modifier = Modifier
				.fillMaxSize()
				.background(Color.Black.copy(alpha = 0.35f))
				.clickable(onClick = onCancel),
			contentAlignment = Alignment.BottomCenter,
		) {
			PollFinishSheet(onConfirm = onConfirm, onCancel = onCancel)
		}
	}
}

@Composable
private fun PollFinishSheet(
	onConfirm: () -> Unit,
	onCancel: () -> Unit,
) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
			.background(palette.surface)
			.clickable(enabled = false, onClick = {})
			.navigationBarsPadding()
			.padding(horizontal = 16.dp, vertical = 12.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Box(
			modifier = Modifier
				.size(width = 36.dp, height = 4.dp)
				.clip(RoundedCornerShape(2.dp))
				.background(palette.borderStrong),
		)
		Text(
			text = stringResource(R.string.conversation_poll_finish_ask),
			style = MeridianType.bodyName,
			color = palette.textPrimary,
			textAlign = TextAlign.Center,
		)
		Text(
			text = stringResource(R.string.conversation_poll_finish_note),
			style = MeridianType.bodySmall,
			color = palette.textSecondary,
			textAlign = TextAlign.Center,
			modifier = Modifier.padding(horizontal = 8.dp),
		)
		PollFinishButton(
			text = stringResource(R.string.conversation_poll_finish_yes),
			color = Color.White,
			background = palette.accentPrimary,
			onClick = onConfirm,
		)
		PollFinishButton(
			text = stringResource(R.string.conversation_poll_finish_no),
			color = palette.textPrimary,
			background = palette.field,
			onClick = onCancel,
		)
	}
}

@Composable
private fun PollFinishButton(
	text: String,
	color: Color,
	background: Color,
	onClick: () -> Unit,
) {
	Text(
		text = text,
		style = MeridianType.bodyName,
		color = color,
		textAlign = TextAlign.Center,
		modifier = Modifier
			.fillMaxWidth()
			.clip(RoundedCornerShape(14.dp))
			.background(background)
			.clickable(onClick = onClick)
			.padding(vertical = 14.dp),
	)
}
