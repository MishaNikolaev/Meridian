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
import com.nmichail.meridian.features.profile.presentation.ProfileIntent
import com.nmichail.meridian.shared.push.domain.entity.PushSettings

@Composable
internal fun NotificationsDialog(
	open: Boolean,
	settings: List<PushSettings>,
	updatingId: Int?,
	locked: Boolean,
	onIntent: (ProfileIntent) -> Unit,
	onDismiss: () -> Unit,
) {
	if (!open || settings.isEmpty()) {
		return
	}

	val context = LocalContext.current
	var pendingToggle by remember { mutableStateOf<Pair<Int, Boolean>?>(null) }
	val permissionLauncher = rememberLauncherForActivityResult(
		ActivityResultContracts.RequestPermission(),
	) { granted ->
		val pending = pendingToggle
		pendingToggle = null
		if (granted && pending != null) {
			onIntent(ProfileIntent.TogglePushSetting(id = pending.first, enabled = pending.second))
		}
	}

	Dialog(onDismissRequest = onDismiss) {
		NotificationsDialogCard(
			settings = settings,
			updatingId = updatingId,
			locked = locked,
			onDismiss = onDismiss,
			onToggle = { id, enabled ->
				if (enabled && !notificationsGranted(context)) {
					pendingToggle = id to true
					if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
						permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
					} else {
						onIntent(ProfileIntent.TogglePushSetting(id = id, enabled = true))
					}
				} else {
					onIntent(ProfileIntent.TogglePushSetting(id = id, enabled = enabled))
				}
			},
		)
	}
}

@Composable
private fun NotificationsDialogCard(
	settings: List<PushSettings>,
	updatingId: Int?,
	locked: Boolean,
	onDismiss: () -> Unit,
	onToggle: (id: Int, enabled: Boolean) -> Unit,
) {
	val shape = RoundedCornerShape(28.dp)
	Column(
		modifier = Modifier
			.width(312.dp)
			.shadow(
				elevation = 6.dp,
				shape = shape,
				ambientColor = palette.elevation3,
				spotColor = palette.elevation3,
			)
			.clip(shape)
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
			settings = settings,
			updatingId = updatingId,
			locked = locked,
			onToggle = onToggle,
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
					.padding(horizontal = 12.dp, vertical = 8.dp),
			)
		}
	}
}

@Composable
private fun NotificationsSettingsList(
	settings: List<PushSettings>,
	updatingId: Int?,
	locked: Boolean,
	onToggle: (id: Int, enabled: Boolean) -> Unit,
) {
	Column(modifier = Modifier.fillMaxWidth()) {
		settings.forEach { item ->
			PushSettingRow(
				item = item,
				enabled = updatingId == null && !locked,
				onToggle = { enabled -> onToggle(item.id, enabled) },
			)
		}
	}
}

@Composable
private fun PushSettingRow(
	item: PushSettings,
	enabled: Boolean,
	onToggle: (Boolean) -> Unit,
) {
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
					onToggle(!item.enabled)
				}
			},
			compact = true,
			activeColor = if (dark) Color(color = 0xFFB8BDC6) else palette.textPrimary,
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
