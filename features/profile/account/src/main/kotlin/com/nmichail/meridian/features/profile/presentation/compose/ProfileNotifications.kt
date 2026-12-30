package com.nmichail.meridian.features.profile.presentation.compose

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.nmichail.meridian.component.ui.control.MUiSwitch
import com.nmichail.meridian.component.ui.control.model.MUiSwitchModel
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.SelectedTheme
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.profile.R
import com.nmichail.meridian.features.profile.presentation.ProfileStore
import com.nmichail.meridian.shared.push.domain.entity.PushSettings

@Composable
internal fun NotificationsDialog(
	content: ProfileStore.State.Content,
	onIntent: (ProfileStore.Intent) -> Unit,
	onDismiss: () -> Unit,
) {
	if (content.pushSettings.isEmpty()) {
		return
	}

	Dialog(onDismissRequest = onDismiss) {
		NotificationsDialogCard(
			content = content,
			onIntent = onIntent,
			onDismiss = onDismiss,
		)
	}
}

@Composable
private fun NotificationsDialogCard(
	content: ProfileStore.State.Content,
	onIntent: (ProfileStore.Intent) -> Unit,
	onDismiss: () -> Unit,
) {
	Column(
		modifier = Modifier
			.width(312.dp)
			.shadow(
				elevation = 6.dp,
				shape = RoundedCornerShape(28.dp),
				ambientColor = palette.elevation3,
				spotColor = palette.elevation3,
			)
			.clip(RoundedCornerShape(28.dp))
			.background(palette.surface)
			.padding(24.dp)
			.fillMaxWidth(),
		verticalArrangement = Arrangement.spacedBy(16.dp),
	) {
		Text(
			text = stringResource(R.string.profile_notifications),
			style = MeridianType.titleSection,
			color = palette.textPrimary,
		)

		NotificationsSettingsList(
			content = content,
			onIntent = onIntent,
		)

		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.End,
		) {
			Text(
				text = stringResource(R.string.profile_notifications_done),
				style = MeridianType.bodyDefault,
				color = palette.textPrimary,
				modifier = Modifier
					.clip(RoundedCornerShape(8.dp))
					.clickable(onClick = onDismiss)
					.padding(
						horizontal = 12.dp,
						vertical = 8.dp
					),
			)
		}
	}
}

@Composable
private fun NotificationsSettingsList(
	content: ProfileStore.State.Content,
	onIntent: (ProfileStore.Intent) -> Unit,
) {
	Column(modifier = Modifier.fillMaxWidth()) {
		content.pushSettings.forEach { item ->
			PushSettingRow(
				item = item,
				enabled = content.updatingPushId == null && content.vacationUntil.isEmpty(),
				onIntent = onIntent,
			)
		}
	}
}

@Composable
private fun PushSettingRow(
	item: PushSettings,
	enabled: Boolean,
	onIntent: (ProfileStore.Intent) -> Unit,
) {
	val context = LocalContext.current
	var pendingEnable by remember { mutableStateOf(false) }
	val permissionLauncher = rememberLauncherForActivityResult(
		ActivityResultContracts.RequestPermission(),
	) { granted ->
		if (granted && pendingEnable) {
			onIntent(ProfileStore.Intent.TogglePushSetting(id = item.id, enabled = true))
		}

		pendingEnable = false
	}

	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(vertical = 8.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Text(
			text = item.description,
			style = MeridianType.bodyDefault,
			color = palette.textPrimary,
			modifier = Modifier.weight(1f),
		)

		val dark = SelectedTheme.isDarkTheme()

		MUiSwitch(
			model = MUiSwitchModel(checked = item.enabled),
			onClick = {
				if (enabled) {
					val next = !item.enabled
					if (next && !notificationsGranted(context)) {
						pendingEnable = true
						if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
							permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
						} else {
							onIntent(ProfileStore.Intent.TogglePushSetting(id = item.id, enabled = true))
						}
					} else {
						onIntent(ProfileStore.Intent.TogglePushSetting(id = item.id, enabled = next))
					}
				}
			},
			compact = true,
			activeColor = palette.controlActive,
			thumbColor = if (dark && item.enabled) Color.Black else palette.controlThumb,
			modifier = Modifier.scale(scaleX = 0.85f, scaleY = 0.9f),
		)
	}
}

private fun notificationsGranted(context: Context): Boolean {
	if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
		return true
	}
	return ContextCompat.checkSelfPermission(
		context,
		Manifest.permission.POST_NOTIFICATIONS,
	) == PackageManager.PERMISSION_GRANTED
}