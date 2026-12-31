package com.nmichail.meridian.features.groups.info.presentation.compose.component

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.nmichail.meridian.component.ui.control.MUiSwitch
import com.nmichail.meridian.component.ui.control.model.MUiSwitchModel
import com.nmichail.meridian.component.ui.theme.MeridianType
import com.nmichail.meridian.component.ui.theme.palette
import com.nmichail.meridian.features.groups.info.R
import com.nmichail.meridian.features.groups.info.presentation.GroupInfoStore

@Composable
internal fun GroupNotificationsDialog(
	state: GroupInfoStore.State.Content,
	onIntent: (GroupInfoStore.Intent) -> Unit,
) {
	if (!state.notificationsDialog) {
		return
	}

	Dialog(onDismissRequest = { onIntent(GroupInfoStore.Intent.CloseNotifications) }) {
		GroupNotificationsDialogCard(
			state = state,
			onIntent = onIntent,
		)
	}
}

@Composable
private fun GroupNotificationsDialogCard(
	state: GroupInfoStore.State.Content,
	onIntent: (GroupInfoStore.Intent) -> Unit,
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
		Row(
			modifier = Modifier.fillMaxWidth(),
			verticalAlignment = Alignment.CenterVertically,
		) {
			Text(
				text = stringResource(R.string.group_notifications_switch),
				style = MeridianType.bodyDefault,
				color = palette.textPrimary,
				modifier = Modifier.weight(1f),
			)

			MUiSwitch(
				model = MUiSwitchModel(checked = state.notificationsEnabled),
				onClick = { onIntent(GroupInfoStore.Intent.ToggleNotifications(enabled = !state.notificationsEnabled)) },
				compact = true,
				activeColor = palette.textPrimary,
				modifier = Modifier.scale(scaleX = 0.85f, scaleY = 0.9f),
			)
		}

		Row(
			modifier = Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.End,
		) {
			Text(
				text = stringResource(R.string.group_notifications_done),
				style = MeridianType.bodyDefault,
				color = palette.textPrimary,
				modifier = Modifier
					.clip(RoundedCornerShape(8.dp))
					.clickable { onIntent(GroupInfoStore.Intent.CloseNotifications) }
					.padding(horizontal = 12.dp, vertical = 8.dp),
			)
		}
	}
}